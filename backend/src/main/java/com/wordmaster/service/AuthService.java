package com.wordmaster.service;

import com.wordmaster.dto.LoginRequest;
import com.wordmaster.dto.LoginResponse;
import com.wordmaster.dto.RegisterRequest;

/**
 * 认证服务接口
 */
public interface AuthService {
    
    /**
     * 用户注册
     */
    void register(RegisterRequest request);
    
    /**
     * 用户登录
     */
    LoginResponse login(LoginRequest request);
    
    /**
     * 获取当前用户信息
     */
    LoginResponse getCurrentUser(Long userId);
}

