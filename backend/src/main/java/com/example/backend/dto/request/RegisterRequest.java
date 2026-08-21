package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;

/**
 * 注册请求 DTO
 */
@Data
public class RegisterRequest {

    /**
     * 手机号，不能为空，且须符合中国手机号格式
     */
    @NotBlank(message = "手机号不能为空")
    @Pattern(regexp = "^1[3-9]\\d{9}$", message = "手机号格式不正确")
    private String phone;

    /**
     * 密码，不能为空
     */
    @NotBlank(message = "密码不能为空")
    private String password;

    /**
     * 昵称，可选，为空时自动生成
     */
    private String nickname;
}