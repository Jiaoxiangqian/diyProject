package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 珠子规格实体类
 * 对应数据库表: bead_spec
 * 用途：存储每种珠子的不同尺寸及对应价格
 */
@Data
@TableName("bead_spec")
public class BeadSpec {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 珠子素材ID（关联 bead_material.id） */
    private Long materialId;

    /** 尺寸（毫米），如：6.0、8.0、10.0 */
    private BigDecimal size;

    /** 现金价格（元） */
    private BigDecimal price;

    /** 最多可抵扣的积分数量（0表示不可抵扣） */
    private Integer pointsDeductible;

    /** 库存数量 */
    private Integer stock;

    /** 状态：1启用 0禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    /** 规格图片（不同尺寸颜色可能不同） */
    private String image;
}