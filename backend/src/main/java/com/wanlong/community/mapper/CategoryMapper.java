package com.wanlong.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wanlong.community.entity.Category;
import org.apache.ibatis.annotations.Mapper;

/**
 * 分类Mapper接口
 * 
 * @author Wanlong Community
 */
@Mapper
public interface CategoryMapper extends BaseMapper<Category> {
}
