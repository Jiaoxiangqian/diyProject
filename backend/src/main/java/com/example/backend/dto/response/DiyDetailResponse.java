package com.example.backend.dto.response;

import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * DIY设计详情响应DTO
 * 包含设计信息和所有珠子详情
 */
@Data
public class DiyDetailResponse {
    private Long id;
    private Long userId;
    private String userName;          // 作者昵称
    private String userAvatar;        // 作者头像
    private String name;
    private String coverImage;
    private Integer isPublic;
    private Integer viewCount;
    private Integer likeCount;
    private BigDecimal totalPrice;
    private Integer totalBeads;
    private BigDecimal wristSize;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    /** 珠子列表（按位置排序） */
    private List<BeadDetail> beads;

    @Data
    public static class BeadDetail {
        private Long specId;
        private String materialName;    // 材质名称（如：白水晶）
        private String specName;        // 规格名称（如：10mm）
        private BigDecimal size;
        private BigDecimal price;
        private Integer position;
        private String image;           // 珠子图片
    }
}