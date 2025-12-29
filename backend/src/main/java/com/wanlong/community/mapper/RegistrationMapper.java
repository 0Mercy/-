package com.wanlong.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.wanlong.community.entity.Registration;
import org.apache.ibatis.annotations.Mapper;

/**
 * 报名Mapper接口
 * 
 * @author Wanlong Community
 */
@Mapper
public interface RegistrationMapper extends BaseMapper<Registration> {
}
