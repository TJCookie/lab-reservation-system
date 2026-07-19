package com.lab.reservation.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lab.reservation.common.ServiceException;
import com.lab.reservation.entity.SysUser;
import com.lab.reservation.mapper.SysUserMapper;
import com.lab.reservation.service.UserService;
import org.springframework.stereotype.Service;

/**
 * 用户业务逻辑实现类
 * 实现了用户登录、注册、密码重置等核心业务逻辑
 * 继承自MyBatis-Plus的ServiceImpl，提供基础的CRUD功能
 *
 */
@Service
public class UserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements UserService {

    /**
     * 用户登录业务逻辑
     * 
     * @param username 用户名
     * @param password 密码
     * @return 登录成功的用户对象
     * @throws ServiceException 当用户名不存在或密码错误时抛出异常
     */
    @Override
    public SysUser login(String username, String password) {
        // 构建查询条件：根据用户名查询
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        // 添加查询条件：用户名等于传入的username
        wrapper.eq(SysUser::getUsername, username);
        
        // 执行查询
        SysUser user = this.getOne(wrapper);
        
        // 验证用户是否存在以及密码是否匹配
        if (user == null || !user.getPassword().equals(password)) {
            throw new ServiceException("Invalid username or password");
        }
        return user;
    }

    /**
     * 用户注册业务逻辑
     * 
     * @param user 待注册的用户实体对象
     * @throws ServiceException 当用户名已存在时抛出异常
     */
    @Override
    public void register(SysUser user) {
        // 检查用户名是否已存在
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, user.getUsername());
        if (this.count(wrapper) > 0) {
            throw new ServiceException("Username already exists");
        }
        
        // 设置默认状态：1表示正常
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        
        // 保存用户信息到数据库
        this.save(user);
    }

    /**
     * 重置用户密码业务逻辑
     * 
     * @param username 用户名
     * @param newPassword 新密码
     */
    @Override
    public void resetPassword(String username, String newPassword) {
        // 查询目标用户
        LambdaQueryWrapper<SysUser> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysUser::getUsername, username);
        SysUser user = this.getOne(wrapper);
        
        // 如果用户存在，更新密码
        if (user != null) {
            user.setPassword(newPassword);
            this.updateById(user);
        }
    }
}
