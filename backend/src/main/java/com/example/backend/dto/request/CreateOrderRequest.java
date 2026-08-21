package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

/**
 * 创建订单请求 DTO
 */
@Data
public class CreateOrderRequest {

    /** 收货人姓名 */
    @NotBlank(message = "收货人姓名不能为空")
    private String receiverName;

    /** 收货人电话 */
    @NotBlank(message = "收货人电话不能为空")
    private String receiverPhone;

    /** 收货人地址 */
    @NotBlank(message = "收货人地址不能为空")
    private String receiverAddress;

    /** 使用的积分（可选，默认0） */
    private Integer usePoints = 0;
}