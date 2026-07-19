package com.lab.reservation.controller;

import com.lab.reservation.common.Result;
import com.lab.reservation.entity.SysUser;
import com.lab.reservation.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户管理控制器
 * 处理用户登录、注册、密码重置等相关请求
 *
 */
@RestController
@RequestMapping("/api/users")
public class UserController {

    @Autowired//依赖注入，自动装配 UserService 实例
    private UserService userService;

    /**
     * 用户登录接口
     * 
     * @param params 包含用户名(username)和密码(password)的Map
     * @return 登录成功返回用户信息，失败返回错误信息
     */
    @PostMapping("/login")
    public Result<SysUser> login(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        return Result.success(userService.login(username, password));
    }
    
    /**
     * 用户注册接口
     * 
     * @param user 用户实体对象，包含用户名、密码、角色等信息
     * @return 注册成功返回成功状态
     */
    @PostMapping("/register")
    public Result<Void> register(@RequestBody SysUser user) {
        userService.register(user);
        return Result.success();
    }
    
    /**
     * 重置管理员密码接口 (仅供开发调试使用)
     * 将admin用户的密码重置为123456
     * 
     * @return 操作成功返回成功状态
     */
    @PostMapping("/reset-admin")
    public Result<Void> resetAdmin() {
        SysUser admin = new SysUser();
        admin.setUsername("admin");
        admin.setPassword("123456");
        // We need a service method to update by username
        userService.resetPassword("admin", "123456");
        return Result.success();
    }
    
    /**
     * 获取所有用户列表接口
     * 
     * @return 返回系统中所有用户的列表
     */
    @GetMapping
    public Result<Object> listUsers() {
        return Result.success(userService.list());
    }
}
