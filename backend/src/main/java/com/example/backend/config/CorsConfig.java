package com.example.backend.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置
 * 解决前端（Vite 默认 localhost:3000）调用后端 API 时的跨域问题
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/api/**")                        // 允许所有 /api/** 接口
                .allowedOriginPatterns("*")                  // 允许所有来源（生产环境建议限定具体域名）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS") // 允许的方法
                .allowCredentials(true)                       // 允许携带 Cookie/Authorization
                .maxAge(3600);                                // 预检请求缓存时间
    }
}