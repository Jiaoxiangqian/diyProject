package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 珠子素材实体类
 * 对应数据库表: bead_material
 * 用途：存储具体珠子名称，如"双A白水晶"、"奶白晶"
 */
@Data
@TableName("bead_material")
public class BeadMaterial {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 所属分类ID（关联 bead_category.id） */
    private Long categoryId;

    /** 珠子名称（如：双A白水晶、奶白晶） */
    private String name;

    /** 品质等级（如：A、AA、AAA） */
    private String quality;

    /** 产地（如：巴西、乌拉圭） */
    private String origin;

    /** 珠子图片URL */
    private String image;

    /** 描述 */
    private String description;

    /** 排序 */
    private Integer sort;

    /** 状态：1启用 0禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}