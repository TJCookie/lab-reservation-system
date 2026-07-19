package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.reservation.entity.CourseInfo;
import com.lab.reservation.mapper.CourseInfoMapper;
import com.lab.reservation.service.CourseService;
import org.springframework.stereotype.Service;

@Service
public class CourseServiceImpl extends ServiceImpl<CourseInfoMapper, CourseInfo> implements CourseService {
}
