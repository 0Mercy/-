package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.Registration;

/**
 * 报名服务接口
 * 
 * @author Wanlong Community
 */
public interface RegistrationService {

    /**
     * 用户报名活动
     */
    void register(Registration registration);

    /**
     * 取消报名
     */
    void cancelRegistration(Long id, Long userId);

    /**
     * 获取我的报名记录
     */
    Page<Registration> getMyRegistrations(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取活动的报名列表
     */
    Page<Registration> getActivityRegistrations(Long activityId, Integer pageNum, Integer pageSize, String status);

    /**
     * 审核报名
     */
    void auditRegistration(Long id, String status, String reason);

    /**
     * 获取报名详情
     */
    Registration getRegistrationById(Long id);
}
