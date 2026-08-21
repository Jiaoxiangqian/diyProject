package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

/**
 * 轮播图实体类
 * 对应表: banner
 */
@Data
@TableName("banner")
public class Banner {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String image;       // 图片URL
    private String linkUrl;     // 跳转链接
    private String title;       // 标题
    private Integer sort;       // 排序（越大越靠前）
    private Integer status;     // 1显示 0隐藏
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}