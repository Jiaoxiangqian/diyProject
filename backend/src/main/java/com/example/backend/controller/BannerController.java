package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.entity.Banner;
import com.example.backend.mapper.BannerMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 轮播图控制器
 * 提供轮播图列表接口
 */
@RestController
@RequestMapping("/api/banner")
@RequiredArgsConstructor
public class BannerController {

    private final BannerMapper bannerMapper;

    /**
     * 获取所有显示的轮播图
     * GET /api/banner/list
     * 按 sort 降序返回
     */
    @GetMapping("/list")
    public Map<String, Object> list() {
        LambdaQueryWrapper<Banner> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Banner::getStatus, 1)          // 只查显示状态
                .orderByDesc(Banner::getSort);     // sort 越大越靠前
        List<Banner> list = bannerMapper.selectList(wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }
}