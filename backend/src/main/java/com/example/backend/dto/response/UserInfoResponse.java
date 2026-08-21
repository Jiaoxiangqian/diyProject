package com.example.backend.dto.response;

import lombok.Data;

/**
 * 用户信息响应 DTO
 * 用于 /api/user/info 接口返回
 */
@Data
public class UserInfoResponse {

    private Long id;
    private String nickname;
    private String avatar;
    private Integer points;

    /**
     * 优惠券数量（当前固定返回0，后续对接优惠券模块）
     */
    private Integer coupons;

    /**
     * 订单统计数据
     */
    private OrderStatistics orderStats;

    @Data
    public static class OrderStatistics {
        private Integer pendingPay;      // 待付款
        private Integer pendingShip;     // 待发货
        private Integer pendingReceive;  // 待收货
        private Integer pendingReview;   // 待评价
    }
}