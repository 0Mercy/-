package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.dto.UpdateProfileDTO;
import com.wanlong.community.entity.User;
import com.wanlong.community.service.UserService;
import com.wanlong.community.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 用户管理控制器
 * 
 * @author Wanlong Community
 */
@Tag(name = "用户管理接口")
@RestController
@RequestMapping("/api/v1/admin/users")
@CrossOrigin
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "获取用户列表")
    @GetMapping
    public Result<Page<User>> getUserList(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) Long roleId) {
        Page<User> page = userService.getUserList(pageNum, pageSize, keyword, roleId);
        return Result.success(page);
    }

    @Operation(summary = "获取用户详情")
    @GetMapping("/{id}")
    public Result<User> getUserById(@PathVariable Long id) {
        User user = userService.getUserById(id);
        return Result.success(user);
    }

    @Operation(summary = "更新用户信息")
    @PutMapping("/{id}")
    public Result<?> updateUser(@PathVariable Long id, @RequestBody User user) {
        user.setId(id);
        userService.updateUser(user);
        return Result.success("更新成功");
    }

    @Operation(summary = "更新用户状态")
    @PatchMapping("/{id}/status")
    public Result<?> updateUserStatus(@PathVariable Long id, @RequestParam Integer status) {
        userService.updateUserStatus(id, status);
        return Result.success("状态更新成功");
    }

    @Operation(summary = "分配角色")
    @PatchMapping("/{id}/role")
    public Result<?> assignRole(@PathVariable Long id, @RequestParam Long roleId) {
        userService.assignRole(id, roleId);
        return Result.success("角色分配成功");
    }

    @Operation(summary = "更新个人资料")
    @PutMapping("/profile")
    public Result<?> updateProfile(@RequestBody UpdateProfileDTO dto, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        userService.updateProfile(userId, dto);
        return Result.success("更新成功");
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
