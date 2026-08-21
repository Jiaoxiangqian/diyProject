package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * DIY设计作品实体类
 * 对应数据库表: diy_design
 * 用途：存储用户保存的设计作品
 */
@Data
@TableName("diy_design")
public class DiyDesign {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 用户ID（关联 users.id） */
    private Long userId;

    /** 设计名称（用户自定义） */
    private String name;

    /** 手围尺寸（厘米） */
    private BigDecimal wristSize;

    /** 封面图URL（作品预览图） */
    private String coverImage;

    /** 总价（快照：保存时计算的总价） */
    private BigDecimal totalPrice;

    /** 珠子总数 */
    private Integer totalBeads;

    /** 是否公开：1公开 0私有 */
    private Integer isPublic;

    /** 浏览量（用于设计广场） */
    private Integer viewCount;

    /** 点赞数（用于设计广场） */
    private Integer likeCount;

    /** 状态：1正常 0已删除（逻辑删除） */
    @TableLogic
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}