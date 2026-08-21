package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.entity.Wiki;
import com.example.backend.mapper.WikiMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 百科控制器
 * 提供百科条目查询
 */
@RestController
@RequestMapping("/api/wiki")
@RequiredArgsConstructor
public class WikiController {

    private final WikiMapper wikiMapper;

    /**
     * 获取百科列表（可按类型过滤）
     * GET /api/wiki/list?type=wuxing
     * 如果不传 type，返回所有启用的百科条目
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) String type) {
        LambdaQueryWrapper<Wiki> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Wiki::getStatus, 1);
        if (type != null && !type.isEmpty()) {
            wrapper.eq(Wiki::getType, type);
        }
        wrapper.orderByAsc(Wiki::getSort);
        List<Wiki> list = wikiMapper.selectList(wrapper);
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }
}