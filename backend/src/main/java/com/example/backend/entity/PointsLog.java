package com.example.backend.entity;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import java.time.LocalDateTime;

@Data
@TableName("points_log")
public class PointsLog {
    @TableId(type = IdType.AUTO)
    private Long id;
    private Long userId;
    private Integer amount;
    private Integer type;   // 1收入 2支出
    private String source;
    private String description;
    @TableField(fill = FieldFill.INSERT)
    private LocalDateTime createTime;
}