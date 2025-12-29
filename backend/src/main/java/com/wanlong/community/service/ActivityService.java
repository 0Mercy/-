package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.Activity;

/**
 * 活动服务接口
 * 
 * @author Wanlong Community
 */
public interface ActivityService {

    /**
     * 分页查询活动列表
     */
    Page<Activity> getActivityPage(Integer pageNum, Integer pageSize, String keyword, Long categoryId, String status);

    /**
     * 获取活动详情
     */
    Activity getActivityById(Long id);

    /**
     * 创建活动
     */
    void createActivity(Activity activity);

    /**
     * 更新活动
     */
    void updateActivity(Activity activity);

    /**
     * 删除活动
     */
    void deleteActivity(Long id);

    /**
     * 审批活动（通过/拒绝）
     */
    void approveActivity(Long id, Boolean approved, String reason);

    /**
     * 获取我创建的活动
     */
    Page<Activity> getMyActivities(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取待审批的活动列表
     */
    Page<Activity> getPendingActivities(Integer pageNum, Integer pageSize);

    /**
     * 审核活动
     */
    void auditActivity(Long id, String auditStatus, String auditRemark);
}
