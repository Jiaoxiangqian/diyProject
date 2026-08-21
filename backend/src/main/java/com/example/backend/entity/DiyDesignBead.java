package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DIY设计-珠子关联实体类
 * 对应数据库表: diy_design_bead
 * 用途：存储设计中的每一颗珠子（支持排序和快照）
 */
@Data
@TableName("diy_design_bead")
public class DiyDesignBead {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 设计ID（关联 diy_design.id） */
    private Long designId;

    /** 珠子规格ID（关联 bead_spec.id） */
    private Long specId;

    /** 位置顺序（从0开始，用于排列） */
    private Integer position;

    /** 当时的价格快照（避免价格变动影响历史） */
    private BigDecimal priceSnapshot;

    /** 当时的尺寸快照 */
    private BigDecimal sizeSnapshot;

    /** 当时的材质名称快照 */
    private String materialNameSnapshot;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}