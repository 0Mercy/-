package com.wanlong.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.exception.BusinessException;
import com.wanlong.community.entity.Activity;
import com.wanlong.community.entity.User;
import com.wanlong.community.mapper.ActivityMapper;
import com.wanlong.community.mapper.UserMapper;
import com.wanlong.community.service.ActivityService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * 活动服务实现类
 * 
 * @author Wanlong Community
 */
@Service
public class ActivityServiceImpl implements ActivityService {

    @Autowired
    private ActivityMapper activityMapper;

    @Autowired
    private UserMapper userMapper;

    @Override
    public Page<Activity> getActivityPage(Integer pageNum, Integer pageSize, String keyword, Long categoryId,
            String status) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();

        // 只显示审核通过的活动（待审核和已拒绝的活动不显示）
        wrapper.eq(Activity::getAuditStatus, "APPROVED");

        // 关键词搜索（标题或内容）
        if (StringUtils.hasText(keyword)) {
            wrapper.and(w -> w.like(Activity::getTitle, keyword).or().like(Activity::getContent, keyword));
        }

        // 分类筛选
        if (categoryId != null) {
            wrapper.eq(Activity::getCategoryId, categoryId);
        }

        // 状态筛选
        if (StringUtils.hasText(status)) {
            wrapper.eq(Activity::getStatus, status);
        }

        // 排序：置顶优先，然后按创建时间倒序
        wrapper.orderByDesc(Activity::getIsTop, Activity::getCreateTime);

        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Activity getActivityById(Long id) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        // 查询创建者信息
        if (activity.getCreatorId() != null) {
            User creator = userMapper.selectById(activity.getCreatorId());
            if (creator != null) {
                activity.setCreatorName(creator.getRealName());
            } else {
                activity.setCreatorName("系统管理员");
            }
        } else {
            // 创建者ID为空时设置默认值
            activity.setCreatorName("系统管理员");
        }

        return activity;
    }

    @Override
    public void createActivity(Activity activity) {
        activityMapper.insert(activity);
    }

    @Override
    public void updateActivity(Activity activity) {
        if (activityMapper.selectById(activity.getId()) == null) {
            throw new BusinessException("活动不存在");
        }
        activityMapper.updateById(activity);
    }

    @Override
    public void deleteActivity(Long id) {
        if (activityMapper.selectById(id) == null) {
            throw new BusinessException("活动不存在");
        }
        activityMapper.deleteById(id);
    }

    @Override
    public void approveActivity(Long id, Boolean approved, String reason) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        if (!"PENDING".equals(activity.getAuditStatus())) {
            throw new BusinessException("该活动不是待审核状态，无法审批");
        }

        if (approved) {
            // 审批通过：设置audit_status为APPROVED，status为PUBLISHED
            activity.setAuditStatus("APPROVED");
            activity.setStatus("PUBLISHED");

            // 将活动创建者升级为活动组织者（roleId=2）
            if (activity.getCreatorId() != null) {
                User creator = userMapper.selectById(activity.getCreatorId());
                if (creator != null && creator.getRoleId() != null && creator.getRoleId() == 3) {
                    // 只有普通用户(roleId=3)才升级为活动组织者
                    creator.setRoleId(2L);
                    userMapper.updateById(creator);
                }
            }
        } else {
            // 审批拒绝：设置audit_status为REJECTED，status保持DRAFT
            activity.setAuditStatus("REJECTED");
            activity.setStatus("DRAFT");
        }

        activityMapper.updateById(activity);
    }

    @Override
    public Page<Activity> getMyActivities(Long userId, Integer pageNum, Integer pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getCreatorId, userId)
                .orderByDesc(Activity::getCreateTime);
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public Page<Activity> getPendingActivities(Integer pageNum, Integer pageSize) {
        Page<Activity> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Activity::getAuditStatus, "PENDING")
                .orderByDesc(Activity::getCreateTime);
        return activityMapper.selectPage(page, wrapper);
    }

    @Override
    public void auditActivity(Long id, String auditStatus, String auditRemark) {
        Activity activity = activityMapper.selectById(id);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        // 只有待审核的活动才能审核
        if (!"PENDING".equals(activity.getAuditStatus())) {
            throw new BusinessException("该活动不是待审核状态");
        }

        // 更新审核信息
        activity.setAuditStatus(auditStatus);
        activity.setAuditRemark(auditRemark);
        activity.setAuditTime(java.time.LocalDateTime.now());

        // 如果审核通过，设置状态为已发布
        if ("APPROVED".equals(auditStatus)) {
            activity.setStatus("PUBLISHED");
        }

        activityMapper.updateById(activity);
    }
}
