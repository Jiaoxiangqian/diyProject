package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 商品列表响应 DTO
 * 用途：只返回前端需要展示的字段，避免暴露敏感信息（如库存、成本价等）
 */
@Data
public class GoodsListResponse {
    private Long id;               // 商品 ID
    private String name;           // 商品名称
    private BigDecimal price;      // 售价
    private BigDecimal pointsPrice; // 积分换购价（可能为 null）
    private String mainImage;      // 主图
    private String tag;            // 标签（热卖/新品/补差）
    private Integer sales;         // 销量（用于前端展示"已售 n 件"）
}