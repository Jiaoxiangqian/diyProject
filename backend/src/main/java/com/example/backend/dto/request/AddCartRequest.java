package com.example.backend.dto.request;

import lombok.Data;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

/**
 * 添加购物车请求 DTO
 */
@Data
public class AddCartRequest {

    @NotNull(message = "商品ID不能为空")
    private Long goodsId;

    @Min(value = 1, message = "数量至少为1")
    private Integer quantity = 1;
}