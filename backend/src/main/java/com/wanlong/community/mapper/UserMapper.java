package com.wanlong.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wanlong.community.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户Mapper接口
 * 
 * @author Wanlong Community
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
