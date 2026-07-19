package com.lab.reservation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.reservation.entity.Reservation;

public interface ReservationService extends IService<Reservation> {
    
    /**
     * Create a reservation with conflict detection
     */
    void createReservation(Reservation reservation);

    /**
     * Check conflict
     */
    boolean checkConflict(Reservation reservation);

    /**
     * Audit reservation (Approve/Reject)
     */
    void auditReservation(Long id, String status, String remark);
}
