package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.reservation.common.ServiceException;
import com.lab.reservation.entity.DeviceInfo;
import com.lab.reservation.entity.LabInfo;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.mapper.ReservationMapper;
import com.lab.reservation.service.DeviceService;
import com.lab.reservation.service.LabService;
import com.lab.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class ReservationServiceImpl extends ServiceImpl<ReservationMapper, Reservation> implements ReservationService {

    @Autowired
    private LabService labService;

    @Autowired
    private DeviceService deviceService;

    @Override
    public List<Reservation> list() {
        List<Reservation> list = super.list();
        for (Reservation res : list) {
            if ("LAB".equals(res.getResourceType())) {
                LabInfo lab = labService.getById(res.getResourceId());
                if (lab != null) {
                    res.setResourceName(lab.getLabName());
                } else {
                    res.setResourceName("Unknown Lab");
                }
            } else if ("DEVICE".equals(res.getResourceType())) {
                DeviceInfo device = deviceService.getById(res.getResourceId());
                if (device != null) {
                    res.setResourceName(device.getDeviceName());
                } else {
                    res.setResourceName("Unknown Device");
                }
            }
        }
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createReservation(Reservation reservation) {
        if (checkConflict(reservation)) {
            throw new ServiceException("Reservation conflict detected. Please choose another time.");
        }
        reservation.setStatus("PENDING");
        reservation.setCreateTime(LocalDateTime.now());
        this.save(reservation);
    }

    @Override
    public boolean checkConflict(Reservation reservation) {
        List<TimeSlot> timeSlots = generateTimeSlots(reservation);

        for (TimeSlot slot : timeSlots) {
            LambdaQueryWrapper<Reservation> queryWrapper = new LambdaQueryWrapper<>();
            queryWrapper.eq(Reservation::getResourceType, reservation.getResourceType())
                    .eq(Reservation::getResourceId, reservation.getResourceId())
                    .in(Reservation::getStatus, "PENDING", "APPROVED")
                    .lt(Reservation::getStartTime, slot.endTime)
                    .gt(Reservation::getEndTime, slot.startTime);
            
            if (this.count(queryWrapper) > 0) {
                return true;
            }
        }
        return false;
    }

    @Override
    public void auditReservation(Long id, String status, String remark) {
        Reservation reservation = this.getById(id);
        if (reservation == null) {
            throw new ServiceException("Reservation not found");
        }
        reservation.setStatus(status);
        reservation.setUpdateTime(LocalDateTime.now());
        // In a real system, we might want to store the remark/audit log separately
        this.updateById(reservation);
    }

    private List<TimeSlot> generateTimeSlots(Reservation reservation) {
        List<TimeSlot> slots = new ArrayList<>();
        if ("MULTIPLE".equals(reservation.getReserveType()) && reservation.getRepeatRule() != null) {
            // Simple parsing of repeat rule: "1,3;4" (Mon, Wed; 4 weeks)
            // Format: "days;weeks" e.g. "1,3;4" means Mon and Wed for 4 weeks
            // This is a simplified implementation.
            try {
                String[] parts = reservation.getRepeatRule().split(";");
                String[] daysStr = parts[0].split(",");
                int weeks = Integer.parseInt(parts[1]);
                List<DayOfWeek> days = new ArrayList<>();
                for (String d : daysStr) {
                    days.add(DayOfWeek.of(Integer.parseInt(d)));
                }

                LocalDateTime current = reservation.getStartTime();
                long durationMinutes = java.time.Duration.between(reservation.getStartTime(), reservation.getEndTime()).toMinutes();
                LocalDateTime endLimit = current.plusWeeks(weeks);

                while (current.isBefore(endLimit)) {
                    if (days.contains(current.getDayOfWeek())) {
                        slots.add(new TimeSlot(current, current.plusMinutes(durationMinutes)));
                    }
                    current = current.plusDays(1);
                }
            } catch (Exception e) {
                // Fallback to single slot if parsing fails
                slots.add(new TimeSlot(reservation.getStartTime(), reservation.getEndTime()));
            }
        } else {
            slots.add(new TimeSlot(reservation.getStartTime(), reservation.getEndTime()));
        }
        return slots;
    }

    private static class TimeSlot {
        LocalDateTime startTime;
        LocalDateTime endTime;

        public TimeSlot(LocalDateTime startTime, LocalDateTime endTime) {
            this.startTime = startTime;
            this.endTime = endTime;
        }
    }
}
