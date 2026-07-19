package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.reservation.entity.DeviceInfo;
import com.lab.reservation.mapper.DeviceInfoMapper;
import com.lab.reservation.service.DeviceService;
import org.springframework.stereotype.Service;

@Service
public class DeviceServiceImpl extends ServiceImpl<DeviceInfoMapper, DeviceInfo> implements DeviceService {
}
