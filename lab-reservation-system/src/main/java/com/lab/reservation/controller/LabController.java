package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.LabInfo;
import com.lab.reservation.service.LabService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/labs")
public class LabController {

    @Autowired
    private LabService labService;

    @PostMapping
    public Result<Void> createLab(@RequestBody LabInfo labInfo) {
        labService.save(labInfo);
        return Result.success();
    }

    @GetMapping
    public Result<List<LabInfo>> listLabs() {
        return Result.success(labService.list());
    }
    
    @PutMapping
    public Result<Void> updateLab(@RequestBody LabInfo labInfo) {
        labService.updateById(labInfo);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteLab(@PathVariable Long id) {
        labService.removeById(id);
        return Result.success();
    }
}
