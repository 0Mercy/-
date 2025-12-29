package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.entity.PointsRecord;
import com.wanlong.community.entity.UserBadge;
import com.wanlong.community.entity.UserPoints;
import com.wanlong.community.mapper.UserMapper;
import com.wanlong.community.service.PointsService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import com.wanlong.community.entity.User;
import com.wanlong.community.utils.JwtUtil;

/**
 * 积分控制器
 */
@Tag(name = "积分管理")
@RestController
@RequestMapping("/api/v1/points")
@RequiredArgsConstructor
public class PointsController {

    private final PointsService pointsService;
    private final UserMapper userMapper;
    private final JwtUtil jwtUtil;

    @Operation(summary = "获取我的积分")
    @GetMapping("/my")
    public Result<UserPoints> getMyPoints(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error("请先登录");
        }

        UserPoints userPoints = pointsService.getUserPoints(userId);
        return Result.success(userPoints);
    }

    @Operation(summary = "获取积分记录")
    @GetMapping("/records")
    public Result<Page<PointsRecord>> getPointsRecords(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {

        Long userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error("请先登录");
        }

        Page<PointsRecord> page = pointsService.getPointsRecords(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取积分排行榜")
    @GetMapping("/ranking")
    public Result<List<Map<String, Object>>> getRanking(
            @RequestParam(defaultValue = "10") Integer limit) {

        // 获取所有用户，按积分排序
        List<User> allUsers = userMapper.selectList(null);

        List<Map<String, Object>> result = allUsers.stream().map(user -> {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", user.getId());
            map.put("realName", user.getRealName());
            map.put("avatar", user.getAvatar());

            // 获取用户积分，没有记录则为0
            UserPoints userPoints = pointsService.getUserPoints(user.getId());
            map.put("totalPoints", userPoints.getTotalPoints());
            map.put("level", userPoints.getLevel());

            return map;
        })
                .sorted((a, b) -> {
                    Integer pointsA = (Integer) a.get("totalPoints");
                    Integer pointsB = (Integer) b.get("totalPoints");
                    return pointsB.compareTo(pointsA); // 降序排列
                })
                .limit(limit)
                .collect(Collectors.toList());

        return Result.success(result);
    }

    @Operation(summary = "获取我的勋章")
    @GetMapping("/badges")
    public Result<List<UserBadge>> getMyBadges(HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        if (userId == null) {
            return Result.error("请先登录");
        }

        List<UserBadge> badges = pointsService.getUserBadges(userId);
        return Result.success(badges);
    }

    @Operation(summary = "获取等级名称")
    @GetMapping("/level-name/{level}")
    public Result<String> getLevelName(@PathVariable Integer level) {
        String[] levelNames = { "", "新手居民", "热心居民", "活跃居民", "优秀居民", "明星居民" };
        if (level >= 1 && level <= 5) {
            return Result.success(levelNames[level]);
        }
        return Result.success("未知等级");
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
