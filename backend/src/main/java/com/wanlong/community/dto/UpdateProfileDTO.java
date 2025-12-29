package com.wanlong.community.dto;

import lombok.Data;

/**
 * 用户信息更新DTO
 * 
 * @author Wanlong Community
 */
@Data
public class UpdateProfileDTO {

    /** 真实姓名 */
    private String realName;

    /** 昵称 */
    private String nickname;

    /** 手机号 */
    private String phone;

    /** 邮箱 */
    private String email;

    /** 头像URL */
    private String avatar;

    /** 性别：0-女 1-男 */
    private Integer gender;

    /** 年龄 */
    private Integer age;
}
