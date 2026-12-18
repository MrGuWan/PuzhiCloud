package com.guwan.industry.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.guwan.common.entity.Product;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductMapper extends BaseMapper<Product> {
}
