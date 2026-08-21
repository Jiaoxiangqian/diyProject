package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DIY设计列表响应DTO
 * 用于"我的设计"和"设计广场"列表展示
 */
@Data
public class DiyListResponse {
    private Long id;
    private String name;
    private String coverImage;
    private Integer isPublic;
    private Integer viewCount;
    private Integer likeCount;
    private BigDecimal totalPrice;
    private Integer totalBeads;
    private LocalDateTime createTime;
}