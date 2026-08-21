package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 商品主表实体类
 * 对应数据库表: goods
 * 用途：存储所有商品信息，包括价格、图片、标签、销量等
 */
@Data
@TableName("goods")
public class Goods {

    @TableId(type = IdType.AUTO)
    private Long id;

    /** 分类ID，关联 category.id，用于商品分类筛选 */
    private Long categoryId;

    /** 商品名称 */
    private String name;

    /** 售价（普通价格） */
    private BigDecimal price;

    /** 积分换购价（仅积分换购商品有值，普通商品为 null） */
    private BigDecimal pointsPrice;

    /** 主图 URL */
    private String mainImage;

    /** 标签：如"热卖"、"新品"、"补差"，用于商品卡片上角标展示 */
    private String tag;

    /** 销量（用于排序和排行榜） */
    private Integer sales;

    /** 热度（用于排行榜，可手动或自动累加） */
    private Integer heat;

    /** 上架状态：1=上架（前端可见），0=下架（前端不可见） */
    private Integer status;

    /** 排序（数值越大越靠前，用于手动置顶商品） */
    private Integer sort;

    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;

    @TableField(fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime updateTime;

    /** 商品简介 */
    private String description;

    /** 详情图列表（JSON数组），存储为字符串 */
    private String detailImages;
}