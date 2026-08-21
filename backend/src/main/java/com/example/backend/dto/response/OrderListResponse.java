package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 订单列表响应 DTO
 * 用于 /api/order/list 接口
 */
@Data
public class OrderListResponse {
    private Long id;                 // 订单ID
    private String orderNo;          // 订单号
    private BigDecimal totalAmount;  // 总价
    private BigDecimal actualAmount; // 实付
    private Integer status;          // 状态码
    private String statusText;       // 状态文字描述
    private LocalDateTime createTime;// 下单时间
    private List<OrderItemBrief> items; // 订单商品列表（快照）

    @Data
    public static class OrderItemBrief {
        private Long goodsId;
        private String goodsName;
        private String mainImage;
        private BigDecimal price;
        private Integer quantity;
    }
}