package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 商品详情响应 DTO
 * 用于 /api/goods/detail/{id} 接口
 */
@Data
public class GoodsDetailResponse {
    private Long id;
    private String name;
    private BigDecimal price;
    private BigDecimal pointsPrice;
    private String mainImage;
    private String tag;
    private Integer sales;
    private String description;
    private List<String> detailImages;   // 详情图列表
}