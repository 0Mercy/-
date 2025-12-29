package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.entity.Activity;
import com.wanlong.community.service.ActivityService;
import com.wanlong.community.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 活动控制器
 * 
 * @author Wanlong Community
 */
@Tag(name = "活动接口")
@RestController
@RequestMapping("/api/v1/activities")
@CrossOrigin
public class ActivityController {

    @Autowired
    private ActivityService activityService;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "分页查询活动列表")
    @GetMapping
    public Result<Page<Activity>> getActivityPage(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String status) {
        Page<Activity> page = activityService.getActivityPage(pageNum, pageSize, keyword, categoryId, status);
        return Result.success(page);
    }

    @Operation(summary = "获取活动详情")
    @GetMapping("/{id}")
    public Result<Activity> getActivityById(@PathVariable Long id) {
        Activity activity = activityService.getActivityById(id);
        return Result.success(activity);
    }

    @Operation(summary = "创建活动")
    @PostMapping
    public Result<?> createActivity(@RequestBody Activity activity, HttpServletRequest request) {
        // 设置创建者ID
        Long userId = getUserIdFromToken(request);
        activity.setCreatorId(userId);

        // 强制设置普通用户创建的活动为待审核状态
        activity.setAuditStatus("PENDING");
        // 待审核的活动状态设为草稿，审核通过后才能发布
        activity.setStatus("DRAFT");

        activityService.createActivity(activity);
        return Result.success("活动创建成功，等待管理员审核");
    }

    @Operation(summary = "更新活动")
    @PutMapping("/{id}")
    public Result<Void> updateActivity(@PathVariable Long id, @RequestBody Activity activity) {
        activity.setId(id);
        activityService.updateActivity(activity);
        return Result.success();
    }

    @Operation(summary = "删除活动")
    @DeleteMapping("/{id}")
    public Result<Void> deleteActivity(@PathVariable Long id) {
        activityService.deleteActivity(id);
        return Result.success();
    }

    @Operation(summary = "审批活动")
    @PatchMapping("/{id}/approve")
    public Result<?> approveActivity(
            @PathVariable Long id,
            @RequestParam Boolean approved,
            @RequestParam(required = false) String reason) {
        activityService.approveActivity(id, approved, reason);
        return Result.success("审批成功");
    }

    @Operation(summary = "获取我创建的活动")
    @GetMapping("/my")
    public Result<Page<Activity>> getMyActivities(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        Page<Activity> page = activityService.getMyActivities(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取待审批的活动列表(管理员)")
    @GetMapping("/pending")
    public Result<Page<Activity>> getPendingActivities(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Activity> page = activityService.getPendingActivities(pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "审核活动(管理员)")
    @PostMapping("/{id}/audit")
    public Result<?> auditActivity(
            @PathVariable Long id,
            @RequestParam String auditStatus,
            @RequestParam(required = false) String auditRemark) {
        activityService.auditActivity(id, auditStatus, auditRemark);
        return Result.success("审核成功");
    }

    /**
     * 从Token中获取用户ID
     */
    private Long getUserIdFromToken(HttpServletRequest request) {
        String token = request.getHeader("Authorization");
        if (token != null && token.startsWith("Bearer ")) {
            token = token.substring(7);
        }
        return jwtUtil.getUserIdFromToken(token);
    }
}
