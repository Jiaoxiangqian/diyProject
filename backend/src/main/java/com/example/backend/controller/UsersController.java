package com.example.backend.controller;

import com.example.backend.dto.request.LoginRequest;
import com.example.backend.dto.request.RegisterRequest;
import com.example.backend.dto.response.UserInfoResponse;
import com.example.backend.service.UsersService;
import com.example.backend.utils.JwtUtil;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 用户控制器
 * 处理登录、注册、获取用户信息等请求
 */
@RestController
@RequestMapping("/api/user")
@RequiredArgsConstructor
public class UsersController {

    private final UsersService usersService;
    private final JwtUtil jwtUtil;

    /**
     * 用户登录
     * POST /api/user/login
     * @param request 登录请求体
     * @return { code, message, data: { token } }
     */
    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@Valid @RequestBody LoginRequest request) {
        String token = usersService.login(request);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "登录成功");

        Map<String, String> data = new HashMap<>();
        data.put("token", token);
        response.put("data", data);

        return ResponseEntity.ok(response);
    }

    /**
     * 用户注册
     * POST /api/user/register
     * @param request 注册请求体
     * @return { code, message }
     */
    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@Valid @RequestBody RegisterRequest request) {
        usersService.register(request);

        Map<String, Object> response = new HashMap<>();
        response.put("code", 200);
        response.put("message", "注册成功");

        return ResponseEntity.ok(response);
    }

    /**
     * 获取当前用户信息
     * GET /api/user/info
     * 需要在 Header 中携带 Authorization: Bearer <token>
     * @return { code, message, data: UserInfoResponse }
     */
    @GetMapping("/info")
    public ResponseEntity<Map<String, Object>> getUserInfo(@RequestHeader(value = "Authorization", required = false) String authHeader) {
        // 1. 校验 Token 是否存在
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return ResponseEntity.status(401).body(Map.of("code", 401, "message", "未登录，请先登录"));
        }

        // 2. 提取 Token 并解析用户ID
        String token = authHeader.substring(7);
        Long userId = jwtUtil.getUserIdFromToken(token);
        if (userId == null) {
            return ResponseEntity.status(401).body(Map.of("code", 401, "message", "Token 无效或已过期，请重新登录"));
        }

        // 3. 获取用户信息
        UserInfoResponse data = usersService.getUserInfo(userId);

        return ResponseEntity.ok(Map.of("code", 200, "message", "success", "data", data));
    }
}