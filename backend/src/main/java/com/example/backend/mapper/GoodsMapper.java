package com.example.backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.example.backend.entity.Goods;
import org.apache.ibatis.annotations.Mapper;

/**
 * 商品 Mapper
 * 继承 BaseMapper 后，自动获得 CRUD 方法
 */
@Mapper
public interface GoodsMapper extends BaseMapper<Goods> {
    // 后续如果有复杂统计（如销量排行 TOP10），可在此扩展
}