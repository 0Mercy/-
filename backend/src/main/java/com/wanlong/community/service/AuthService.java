package com.wanlong.community.service;

import com.wanlong.community.dto.LoginDTO;
import com.wanlong.community.dto.RegisterDTO;
import com.wanlong.community.vo.LoginVO;

/**
 * 认证服务接口
 * 
 * @author Wanlong Community
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO);

    /**
     * 用户注册
     */
    void register(RegisterDTO registerDTO);
}
