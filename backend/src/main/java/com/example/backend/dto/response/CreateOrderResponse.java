package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.util.List;

/**
 * 创建订单响应 DTO
 */
@Data
public class CreateOrderResponse {
    private Long orderId;
    private String orderNo;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private Integer pointsDeducted;
    private Integer pointsEarned;
    private Integer status;
    private List<OrderItemPreview> items;

    @Data
    public static class OrderItemPreview {
        private Long goodsId;
        private String goodsName;
        private String mainImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal totalPrice;
    }
}