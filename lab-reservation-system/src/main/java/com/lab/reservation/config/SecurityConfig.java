package com.lab.reservation.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.web.SecurityFilterChain;

/**
 * Spring Security 安全配置类
 * 配置系统的安全访问规则，包括请求授权、CSRF防护等
 *
 */
@Configuration
@EnableWebSecurity
public class SecurityConfig {

    /**
     * 配置安全过滤链
     * 定义HTTP请求的访问控制规则
     * 
     * @param http HttpSecurity对象，用于构建安全配置
     * @return SecurityFilterChain 安全过滤链实例
     * @throws Exception 配置过程可能抛出的异常
     */
    @Bean
    public SecurityFilterChain filterChain(HttpSecurity http) throws Exception {
        http
            // 关闭 CSRF (跨站请求伪造) 防护，因为是前后端分离项目，且暂时使用简单认证
            .csrf().disable()
            // 开始配置请求授权规则
            .authorizeRequests()
            // 放行登录接口和所有 /api/** 接口 (根据需求，目前开放所有API以便调试)
            // 在生产环境中，应该只放行登录/注册接口，其他接口需要认证
            .antMatchers("/api/users/login", "/api/**").permitAll() 
            // 其他所有请求都需要经过身份认证
            .anyRequest().authenticated();
            
        // 构建并返回安全过滤链
        return http.build();
    }
}
