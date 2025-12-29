package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.dto.UpdateProfileDTO;
import com.wanlong.community.entity.User;

/**
 * 用户服务接口
 * 
 * @author Wanlong Community
 */
public interface UserService {

    /**
     * 获取用户列表（分页）
     */
    Page<User> getUserList(Integer pageNum, Integer pageSize, String keyword, Long roleId);

    /**
     * 获取用户详情
     */
    User getUserById(Long id);

    /**
     * 更新用户信息
     */
    void updateUser(User user);

    /**
     * 更新用户状态
     */
    void updateUserStatus(Long id, Integer status);

    /**
     * 分配角色
     */
    void assignRole(Long userId, Long roleId);

    /**
     * 更新个人资料
     */
    void updateProfile(Long userId, UpdateProfileDTO dto);
}
