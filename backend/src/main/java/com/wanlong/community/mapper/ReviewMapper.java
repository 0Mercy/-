package com.wanlong.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wanlong.community.entity.Review;
import org.apache.ibatis.annotations.Mapper;

/**
 * 活动评价Mapper接口
 * 
 * @author Wanlong Community
 */
@Mapper
public interface ReviewMapper extends BaseMapper<Review> {
}
