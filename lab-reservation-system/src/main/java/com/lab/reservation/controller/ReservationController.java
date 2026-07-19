package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.Reservation;
import com.lab.reservation.service.ReservationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

import java.util.Map;

@RestController
@RequestMapping("/api/reservations")
public class ReservationController {

    @Autowired
    private ReservationService reservationService;

    @PostMapping
    public Result<Void> createReservation(@RequestBody Reservation reservation) {
        reservationService.createReservation(reservation);
        return Result.success();
    }

    @GetMapping
    public Result<List<Reservation>> listReservations() {
        return Result.success(reservationService.list());
    }
    
    @PostMapping("/{id}/audit")
    public Result<Void> auditReservation(@PathVariable Long id, @RequestBody Map<String, String> params) {
        String status = params.get("status");
        String remark = params.get("remark");
        reservationService.auditReservation(id, status, remark);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteReservation(@PathVariable Long id) {
        reservationService.removeById(id);
        return Result.success();
    }
}
