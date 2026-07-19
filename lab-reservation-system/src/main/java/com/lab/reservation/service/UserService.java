package com.lab.reservation.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.lab.reservation.entity.SysUser;

public interface UserService extends IService<SysUser> {
    SysUser login(String username, String password);
    void register(SysUser user);
    void resetPassword(String username, String newPassword);
}
