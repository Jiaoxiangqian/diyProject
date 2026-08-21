package com.example.backend.dto.request;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

import java.math.BigDecimal;
import java.util.List;

/**
 * 保存DIY设计请求DTO
 * 前端将用户选择的所有珠子规格ID及顺序传给后端
 */
@Data
public class SaveDiyRequest {

    /** 设计名称（必填） */
    @NotBlank(message = "设计名称不能为空")
    private String name;

    /** 手围尺寸（厘米） */
    private BigDecimal wristSize;

    /** 封面图URL（可选，如果未传，后端可自动生成） */
    private String coverImage;

    /** 是否公开：1公开 0私有（默认0） */
    private Integer isPublic = 0;

    /** 珠子列表：包含规格ID和位置顺序 */
    @NotNull(message = "珠子列表不能为空")
    private List<BeadItem> beads;

    /**
     * 单颗珠子信息
     */
    @Data
    public static class BeadItem {
        /** 珠子规格ID（对应 bead_spec.id） */
        @NotNull(message = "规格ID不能为空")
        private Long specId;

        /** 位置顺序（从0开始） */
        @NotNull(message = "位置不能为空")
        private Integer position;
    }
}