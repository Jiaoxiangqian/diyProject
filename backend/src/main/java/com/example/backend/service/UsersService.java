package com.example.backend.service;

import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserInfoResponse;
import com.example.backend.entity.Users;

/**
 * 用户服务接口
 */
public interface UsersService {

    /**
     * 用户登录
     * @param request 登录请求（用户名 + 密码）
     * @return JWT Token
     */
    String login(LoginRequest request);

    /**
     * 用户注册
     * @param request 注册请求（手机号 + 密码 + 昵称）
     */
    void register(RegisterRequest request);

    /**
     * 获取当前登录用户信息
     * @param userId 用户ID
     * @return 用户信息响应
     */
    UserInfoResponse getUserInfo(Long userId);

    /**
     * 根据ID获取用户实体
     * @param userId 用户ID
     * @return 用户实体
     */
    Users getById(Long userId);
}