package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;

/**
 * 购物车列表响应 DTO
 * 包含商品信息 + 购物车状态
 */
@Data
public class CartListResponse {
    private Long id;              // 购物车项ID
    private Long goodsId;         // 商品ID
    private String goodsName;     // 商品名称
    private BigDecimal price;     // 商品单价
    private String mainImage;     // 商品主图
    private Integer quantity;     // 数量
    private Integer selected;     // 是否勾选
    private BigDecimal totalPrice; // 小计 = price * quantity
}