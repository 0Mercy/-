package com.wanlong.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.exception.BusinessException;
import com.wanlong.community.entity.Activity;
import com.wanlong.community.entity.Registration;
import com.wanlong.community.mapper.ActivityMapper;
import com.wanlong.community.mapper.RegistrationMapper;
import com.wanlong.community.service.RegistrationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;

/**
 * 报名服务实现类
 * 
 * @author Wanlong Community
 */
@Service
public class RegistrationServiceImpl implements RegistrationService {

    @Autowired
    private RegistrationMapper registrationMapper;

    @Autowired
    private ActivityMapper activityMapper;

    @Override
    public void register(Registration registration) {
        // 1. 验证活动是否存在
        Activity activity = activityMapper.selectById(registration.getActivityId());
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }

        // 2. 检查报名时间
        LocalDateTime now = LocalDateTime.now();
        if (now.isBefore(activity.getRegistrationStart())) {
            throw new BusinessException("报名尚未开始");
        }
        if (now.isAfter(activity.getRegistrationEnd())) {
            throw new BusinessException("报名已结束");
        }

        // 3. 检查是否已报名
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, registration.getActivityId())
                .eq(Registration::getUserId, registration.getUserId())
                .ne(Registration::getStatus, "CANCELLED");
        if (registrationMapper.selectCount(wrapper) > 0) {
            throw new BusinessException("您已报名该活动");
        }

        // 4. 检查名额
        wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, registration.getActivityId())
                .in(Registration::getStatus, "APPROVED", "PENDING");
        long count = registrationMapper.selectCount(wrapper);
        if (count >= activity.getMaxParticipants()) {
            throw new BusinessException("报名人数已满");
        }

        // 5. 设置报名状态
        if (activity.getNeedAudit() == 1) {
            registration.setStatus("PENDING"); // 待审核
        } else {
            registration.setStatus("APPROVED"); // 自动通过
        }

        // 6. 保存报名记录
        registrationMapper.insert(registration);
    }

    @Override
    public void cancelRegistration(Long id, Long userId) {
        Registration registration = registrationMapper.selectById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }

        if (!registration.getUserId().equals(userId)) {
            throw new BusinessException("无权取消此报名");
        }

        if ("CANCELLED".equals(registration.getStatus())) {
            throw new BusinessException("报名已取消");
        }

        registration.setStatus("CANCELLED");
        registrationMapper.updateById(registration);
    }

    @Override
    public Page<Registration> getMyRegistrations(Long userId, Integer pageNum, Integer pageSize) {
        Page<Registration> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId)
                .orderByDesc(Registration::getRegistrationTime);
        Page<Registration> result = registrationMapper.selectPage(page, wrapper);

        // 填充活动标题
        for (Registration registration : result.getRecords()) {
            Activity activity = activityMapper.selectById(registration.getActivityId());
            if (activity != null) {
                registration.setActivityTitle(activity.getTitle());
            }
        }

        return result;
    }

    @Override
    public Page<Registration> getActivityRegistrations(Long activityId, Integer pageNum, Integer pageSize,
            String status) {
        Page<Registration> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getActivityId, activityId);

        if (StringUtils.hasText(status)) {
            wrapper.eq(Registration::getStatus, status);
        }

        wrapper.orderByDesc(Registration::getRegistrationTime);
        return registrationMapper.selectPage(page, wrapper);
    }

    @Override
    public void auditRegistration(Long id, String status, String reason) {
        Registration registration = registrationMapper.selectById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }

        if (!"PENDING".equals(registration.getStatus())) {
            throw new BusinessException("该报名已审核");
        }

        registration.setStatus(status);
        registration.setAuditReason(reason);
        registration.setAuditTime(LocalDateTime.now());
        registrationMapper.updateById(registration);
    }

    @Override
    public Registration getRegistrationById(Long id) {
        Registration registration = registrationMapper.selectById(id);
        if (registration == null) {
            throw new BusinessException("报名记录不存在");
        }
        return registration;
    }
}
