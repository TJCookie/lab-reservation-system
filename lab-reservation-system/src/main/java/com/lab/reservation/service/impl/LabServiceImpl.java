package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.reservation.entity.LabInfo;
import com.lab.reservation.mapper.LabInfoMapper;
import com.lab.reservation.service.LabService;
import org.springframework.stereotype.Service;

@Service
public class LabServiceImpl extends ServiceImpl<LabInfoMapper, LabInfo> implements LabService {
}
