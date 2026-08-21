package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.BeadCategory;
import org.apache.ibatis.annotations.Mapper;

/**
 * 珠子分类 Mapper
 * 继承 BaseMapper 后，自动获得 CRUD 方法
 */
@Mapper
public interface BeadCategoryMapper extends BaseMapper<BeadCategory> {
    // 如需自定义查询，可在此添加方法
}