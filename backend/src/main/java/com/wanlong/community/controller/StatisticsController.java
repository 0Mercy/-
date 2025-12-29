package com.wanlong.community.controller;

import com.wanlong.community.common.result.Result;
import com.wanlong.community.mapper.*;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.wanlong.community.entity.*;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.*;

/**
 * 数据统计控制器
 */
@Tag(name = "数据统计")
@RestController
@RequestMapping("/api/v1/statistics")
@RequiredArgsConstructor
public class StatisticsController {

    private final UserMapper userMapper;
    private final ActivityMapper activityMapper;
    private final RegistrationMapper registrationMapper;
    private final ReviewMapper reviewMapper;
    private final CategoryMapper categoryMapper;

    @Operation(summary = "获取概览统计")
    @GetMapping("/overview")
    public Result<Map<String, Object>> getOverview() {
        Map<String, Object> data = new HashMap<>();

        // 用户总数
        data.put("userCount", userMapper.selectCount(null));

        // 活动总数
        data.put("activityCount", activityMapper.selectCount(null));

        // 报名总数
        data.put("registrationCount", registrationMapper.selectCount(null));

        // 评价总数
        data.put("evaluationCount", reviewMapper.selectCount(null));

        // 待审核活动数
        LambdaQueryWrapper<Activity> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Activity::getAuditStatus, "PENDING");
        data.put("pendingActivityCount", activityMapper.selectCount(pendingWrapper));

        // 已发布活动数
        LambdaQueryWrapper<Activity> publishedWrapper = new LambdaQueryWrapper<>();
        publishedWrapper.eq(Activity::getAuditStatus, "APPROVED");
        data.put("publishedActivityCount", activityMapper.selectCount(publishedWrapper));

        return Result.success(data);
    }

    @Operation(summary = "获取活动状态分布")
    @GetMapping("/activity-status")
    public Result<List<Map<String, Object>>> getActivityStatusDistribution() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 待审核
        LambdaQueryWrapper<Activity> pendingWrapper = new LambdaQueryWrapper<>();
        pendingWrapper.eq(Activity::getAuditStatus, "PENDING");
        Map<String, Object> pending = new HashMap<>();
        pending.put("name", "待审核");
        pending.put("value", activityMapper.selectCount(pendingWrapper));
        result.add(pending);

        // 已通过
        LambdaQueryWrapper<Activity> approvedWrapper = new LambdaQueryWrapper<>();
        approvedWrapper.eq(Activity::getAuditStatus, "APPROVED");
        Map<String, Object> approved = new HashMap<>();
        approved.put("name", "已通过");
        approved.put("value", activityMapper.selectCount(approvedWrapper));
        result.add(approved);

        // 已拒绝
        LambdaQueryWrapper<Activity> rejectedWrapper = new LambdaQueryWrapper<>();
        rejectedWrapper.eq(Activity::getAuditStatus, "REJECTED");
        Map<String, Object> rejected = new HashMap<>();
        rejected.put("name", "已拒绝");
        rejected.put("value", activityMapper.selectCount(rejectedWrapper));
        result.add(rejected);

        return Result.success(result);
    }

    @Operation(summary = "获取分类活动统计")
    @GetMapping("/category-activity")
    public Result<List<Map<String, Object>>> getCategoryActivityCount() {
        List<Map<String, Object>> result = new ArrayList<>();

        // 获取所有分类
        List<Category> categories = categoryMapper.selectList(null);

        for (Category category : categories) {
            LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
            wrapper.eq(Activity::getCategoryId, category.getId());

            Map<String, Object> item = new HashMap<>();
            item.put("name", category.getCategoryName());
            item.put("value", activityMapper.selectCount(wrapper));
            result.add(item);
        }

        return Result.success(result);
    }

    @Operation(summary = "获取最近7天注册用户数")
    @GetMapping("/recent-users")
    public Result<List<Map<String, Object>>> getRecentUserRegistrations() {
        List<Map<String, Object>> result = new ArrayList<>();

        LocalDateTime now = LocalDateTime.now();
        for (int i = 6; i >= 0; i--) {
            LocalDateTime dayStart = now.minusDays(i).withHour(0).withMinute(0).withSecond(0);
            LocalDateTime dayEnd = dayStart.plusDays(1);

            LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
            wrapper.ge(User::getCreateTime, dayStart)
                    .lt(User::getCreateTime, dayEnd);

            Map<String, Object> item = new HashMap<>();
            item.put("date", dayStart.toLocalDate().toString());
            item.put("count", userMapper.selectCount(wrapper));
            result.add(item);
        }

        return Result.success(result);
    }

    @Operation(summary = "获取最近活动列表")
    @GetMapping("/recent-activities")
    public Result<List<Activity>> getRecentActivities() {
        LambdaQueryWrapper<Activity> wrapper = new LambdaQueryWrapper<>();
        wrapper.orderByDesc(Activity::getCreateTime)
                .last("LIMIT 5");

        return Result.success(activityMapper.selectList(wrapper));
    }
}
