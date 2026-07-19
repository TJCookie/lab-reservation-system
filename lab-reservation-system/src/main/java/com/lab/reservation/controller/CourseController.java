package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.CourseInfo;
import com.lab.reservation.service.CourseService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/courses")
public class CourseController {

    @Autowired
    private CourseService courseService;

    @PostMapping
    public Result<Void> createCourse(@RequestBody CourseInfo courseInfo) {
        courseService.save(courseInfo);
        return Result.success();
    }

    @GetMapping
    public Result<List<CourseInfo>> listCourses() {
        return Result.success(courseService.list());
    }
    
    @PutMapping
    public Result<Void> updateCourse(@RequestBody CourseInfo courseInfo) {
        courseService.updateById(courseInfo);
        return Result.success();
    }
    
    @DeleteMapping("/{id}")
    public Result<Void> deleteCourse(@PathVariable Long id) {
        courseService.removeById(id);
        return Result.success();
    }
}
