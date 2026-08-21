package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 百科实体类
 * 对应表: wiki
 */
@Data
@TableName("wiki")
public class Wiki {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String type;        // 类型: wuxing, constellation, zodiac, birthstone, dictionary
    private String name;
    private String icon;        // 图标/小图
    private String description;
    private String content;     // 富文本详情（预留）
    private Integer sort;
    private Integer status;     // 1启用 0禁用
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;
}