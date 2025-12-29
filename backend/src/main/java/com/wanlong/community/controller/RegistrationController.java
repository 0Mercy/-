package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.entity.Registration;
import com.wanlong.community.service.RegistrationService;
import com.wanlong.community.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 报名控制器
 * 
 * @author Wanlong Community
 */
@Tag(name = "报名接口")
@RestController
@RequestMapping("/api/v1/registrations")
@CrossOrigin
public class RegistrationController {

    @Autowired
    private RegistrationService registrationService;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "报名活动")
    @PostMapping
    public Result<?> register(@RequestBody Registration registration, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        registration.setUserId(userId);
        registrationService.register(registration);
        return Result.success("报名成功");
    }

    @Operation(summary = "取消报名")
    @DeleteMapping("/{id}")
    public Result<?> cancelRegistration(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        registrationService.cancelRegistration(id, userId);
        return Result.success("取消成功");
    }

    @Operation(summary = "我的报名记录")
    @GetMapping("/my")
    public Result<Page<Registration>> getMyRegistrations(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        Page<Registration> page = registrationService.getMyRegistrations(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取活动的报名列表（管理员）")
    @GetMapping("/activity/{activityId}")
    public Result<Page<Registration>> getActivityRegistrations(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String status) {
        Page<Registration> page = registrationService.getActivityRegistrations(activityId, pageNum, pageSize, status);
        return Result.success(page);
    }

    @Operation(summary = "审核报名")
    @PatchMapping("/{id}/audit")
    public Result<?> auditRegistration(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String reason) {
        registrationService.auditRegistration(id, status, reason);
        return Result.success("审核成功");
    }

    @Operation(summary = "获取报名详情")
    @GetMapping("/{id}")
    public Result<Registration> getRegistrationById(@PathVariable Long id) {
        Registration registration = registrationService.getRegistrationById(id);
        return Result.success(registration);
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
