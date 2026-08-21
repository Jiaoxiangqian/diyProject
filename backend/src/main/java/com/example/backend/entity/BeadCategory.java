package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 珠子分类实体类
 * 对应数据库表: bead_category
 * 用途：管理左侧分类栏，如"白水晶"、"粉水晶"等
 */
@Data
@TableName("bead_category")
public class BeadCategory {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类名称（如：白水晶、粉水晶、黄水晶） */
    private String name;

    /** 分类图标URL（可选） */
    private String icon;

    /** 排序，数值越小越靠前 */
    private Integer sort;

    /** 状态：1启用 0禁用 */
    private Integer status;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}