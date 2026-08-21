package com.example.backend.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.example.backend.dto.response.GoodsDetailResponse;
import com.example.backend.dto.response.GoodsListResponse;
import com.example.backend.entity.Category;
import com.example.backend.entity.Goods;
import com.example.backend.mapper.CategoryMapper;
import com.example.backend.mapper.GoodsMapper;
import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 商品控制器
 * 提供商品列表查询和分类查询接口
 * 所有接口均无需认证（可匿名访问），因为商品列表是公开的
 */
@RestController
@RequestMapping("/api/goods")
@RequiredArgsConstructor  // 自动注入 final 字段
public class GoodsController {

    private final GoodsMapper goodsMapper;
    private final CategoryMapper categoryMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();


    /**
     * 获取商品列表
     * 请求路径：GET /api/goods/list
     * 请求参数：categoryId（可选），不传则返回所有上架商品
     * 返回格式：{ code, message, data: GoodsListResponse[] }
     */
    @GetMapping("/list")
    public Map<String, Object> list(@RequestParam(required = false) Long categoryId) {
        // 1. 构建查询条件
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);  // 只查上架商品（1=上架）

        // 如果传入了 categoryId 且大于 0，则按分类筛选
        if (categoryId != null && categoryId > 0) {
            wrapper.eq(Goods::getCategoryId, categoryId);
        }

        // 排序：先按 sort 降序（手动置顶），再按 id 降序（新商品优先）
        wrapper.orderByDesc(Goods::getSort)
                .orderByDesc(Goods::getId);

        // 2. 执行查询
        List<Goods> goodsList = goodsMapper.selectList(wrapper);

        // 3. 转换为响应 DTO（只返回前端需要的字段）
        List<GoodsListResponse> data = goodsList.stream().map(g -> {
            GoodsListResponse r = new GoodsListResponse();
            r.setId(g.getId());
            r.setName(g.getName());
            r.setPrice(g.getPrice());
            r.setPointsPrice(g.getPointsPrice());  // 可能为 null
            r.setMainImage(g.getMainImage());
            r.setTag(g.getTag());
            r.setSales(g.getSales());
            return r;
        }).collect(Collectors.toList());

        // 4. 封装统一响应格式
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }

    /**
     * 获取所有分类列表
     * 请求路径：GET /api/goods/categories
     * 返回格式：{ code, message, data: Category[] }
     * 用途：供前端渲染横向滚动的分类 Tab
     */
    @GetMapping("/categories")
    public Map<String, Object> categories() {
        // 1. 构建查询条件：只查启用状态，按 sort 升序排列
        LambdaQueryWrapper<Category> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Category::getStatus, 1)      // 1=启用
                .orderByAsc(Category::getSort);   // 数值越小越靠前

        // 2. 执行查询
        List<Category> list = categoryMapper.selectList(wrapper);

        // 3. 返回统一格式
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", list);
        return result;
    }
    /**
     * 获取排行榜（按热度或销量）
     * GET /api/goods/rank?type=heat  或  type=sales
     * @param type 排序类型：heat 或 sales，默认 heat
     * @return 排行榜商品列表（最多10条）
     */
    @GetMapping("/rank")
    public Map<String, Object> rank(@RequestParam(defaultValue = "heat") String type) {
        // 构建查询条件：只查上架商品
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1);

        // 根据 type 决定排序字段
        if ("sales".equalsIgnoreCase(type)) {
            wrapper.orderByDesc(Goods::getSales);
        } else {
            // 默认按热度排序
            wrapper.orderByDesc(Goods::getHeat);
        }

        // 只取前 10 条
        wrapper.last("LIMIT 10");
        List<Goods> goodsList = goodsMapper.selectList(wrapper);

        // 转换为简化 DTO（与商品列表共用 GoodsListResponse）
        List<GoodsListResponse> data = goodsList.stream().map(g -> {
            GoodsListResponse r = new GoodsListResponse();
            r.setId(g.getId());
            r.setName(g.getName());
            r.setPrice(g.getPrice());
            r.setPointsPrice(g.getPointsPrice());
            r.setMainImage(g.getMainImage());
            r.setTag(g.getTag());
            r.setSales(g.getSales());
            return r;
        }).collect(Collectors.toList());

        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }
    /**
     * 商品搜索（按名称模糊匹配）
     * GET /api/goods/search?keyword=水晶
     * @param keyword 搜索关键词（必填）
     * @return 匹配的商品列表（仅上架商品）
     */
    @GetMapping("/search")
    public Map<String, Object> search(@RequestParam String keyword) {
        // 1. 参数校验：关键词不能为空
        if (keyword == null || keyword.trim().isEmpty()) {
            Map<String, Object> error = new HashMap<>();
            error.put("code", 400);
            error.put("message", "搜索关键词不能为空");
            return error;
        }

        // 2. 构建模糊查询条件
        LambdaQueryWrapper<Goods> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Goods::getStatus, 1)  // 只查上架商品
                .like(Goods::getName, keyword.trim())  // LIKE %keyword%
                .orderByDesc(Goods::getSales);  // 按销量降序

        // 3. 执行查询（最多返回 20 条，避免数据量过大）
        wrapper.last("LIMIT 20");
        List<Goods> goodsList = goodsMapper.selectList(wrapper);

        // 4. 转换为响应 DTO
        List<GoodsListResponse> data = goodsList.stream().map(g -> {
            GoodsListResponse r = new GoodsListResponse();
            r.setId(g.getId());
            r.setName(g.getName());
            r.setPrice(g.getPrice());
            r.setPointsPrice(g.getPointsPrice());
            r.setMainImage(g.getMainImage());
            r.setTag(g.getTag());
            r.setSales(g.getSales());
            return r;
        }).collect(Collectors.toList());

        // 5. 返回统一格式
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", data);
        return result;
    }
    /**
     * 获取商品详情
     * GET /api/goods/detail/{id}
     * @param id 商品ID
     * @return 商品详情数据
     */
    @GetMapping("/detail/{id}")
    public Map<String, Object> detail(@PathVariable Long id) {
        // 1. 查询商品
        Goods goods = goodsMapper.selectById(id);
        if (goods == null || goods.getStatus() != 1) {
            return Map.of("code", 404, "message", "商品不存在或已下架");
        }

        // 2. 转换为响应 DTO
        GoodsDetailResponse response = new GoodsDetailResponse();
        response.setId(goods.getId());
        response.setName(goods.getName());
        response.setPrice(goods.getPrice());
        response.setPointsPrice(goods.getPointsPrice());
        response.setMainImage(goods.getMainImage());
        response.setTag(goods.getTag());
        response.setSales(goods.getSales());
        response.setDescription(goods.getDescription());

        // 3. 解析 detail_images JSON 字符串为 List<String>
        if (goods.getDetailImages() != null && !goods.getDetailImages().isEmpty()) {
            try {
                List<String> images = objectMapper.readValue(
                        goods.getDetailImages(),
                        new TypeReference<List<String>>() {}
                );
                response.setDetailImages(images);
            } catch (Exception e) {
                // 解析失败时设为 null，不影响主流程
                response.setDetailImages(null);
            }
        }

        // 4. 返回统一格式
        Map<String, Object> result = new HashMap<>();
        result.put("code", 200);
        result.put("message", "success");
        result.put("data", response);
        return result;
    }
}