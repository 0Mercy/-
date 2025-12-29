package com.wanlong.community.vo;

import lombok.Data;

/**
 * 登录返回VO
 * 
 * @author Wanlong Community
 */
@Data
public class LoginVO {

    /** Token */
    private String token;

    /** 用户ID */
    private Long userId;

    /** 用户名 */
    private String username;

    /** 真实姓名 */
    private String realName;

    /** 角色ID */
    private Long roleId;
}
