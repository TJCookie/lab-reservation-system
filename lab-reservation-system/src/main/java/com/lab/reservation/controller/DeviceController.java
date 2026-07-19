package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.DeviceInfo;
import com.lab.reservation.service.DeviceService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/devices")
public class DeviceController {

    @Autowired
    private DeviceService deviceService;

    @PostMapping
    public Result<Void> createDevice(@RequestBody DeviceInfo deviceInfo) {
        deviceService.save(deviceInfo);
        return Result.success();
    }

    @GetMapping
    public Result<List<DeviceInfo>> listDevices() {
        return Result.success(deviceService.list());
    }
    
    @PutMapping
    public Result<Void> updateDevice(@RequestBody DeviceInfo deviceInfo) {
        deviceService.updateById(deviceInfo);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteDevice(@PathVariable Long id) {
        deviceService.removeById(id);
        return Result.success();
    }
}
