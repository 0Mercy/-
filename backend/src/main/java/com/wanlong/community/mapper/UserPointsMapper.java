package com.wanlong.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wanlong.community.entity.UserPoints;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
 * 用户积分Mapper
 */
@Mapper
public interface UserPointsMapper extends BaseMapper<UserPoints> {

    /**
     * 获取积分排行榜
     */
    @Select("SELECT * FROM user_points ORDER BY total_points DESC LIMIT #{limit}")
    List<UserPoints> getRanking(@Param("limit") int limit);
}
