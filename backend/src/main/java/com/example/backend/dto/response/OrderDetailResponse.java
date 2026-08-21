package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单详情响应 DTO
 */
@Data
public class OrderDetailResponse {
    private Long id;
    private String orderNo;
    private BigDecimal totalAmount;
    private BigDecimal actualAmount;
    private Integer pointsDeducted;
    private Integer status;
    private String statusText;
    private String receiverName;
    private String receiverPhone;
    private String receiverAddress;
    private LocalDateTime createTime;
    private LocalDateTime payTime;
    private LocalDateTime shipTime;
    private LocalDateTime finishTime;
    private List<OrderItemDetail> items;

    @Data
    public static class OrderItemDetail {
        private Long goodsId;
        private String goodsName;
        private String mainImage;
        private BigDecimal price;
        private Integer quantity;
        private BigDecimal totalPrice;
    }
}