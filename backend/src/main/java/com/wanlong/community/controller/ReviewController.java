package com.wanlong.community.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.result.Result;
import com.wanlong.community.entity.Review;
import com.wanlong.community.service.ReviewService;
import com.wanlong.community.utils.JwtUtil;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpServletRequest;

/**
 * 活动评价控制器
 * 
 * @author Wanlong Community
 */
@Tag(name = "活动评价接口")
@RestController
@RequestMapping("/api/v1/reviews")
@CrossOrigin
public class ReviewController {

    @Autowired
    private ReviewService reviewService;

    @Autowired
    private JwtUtil jwtUtil;

    @Operation(summary = "提交活动评价")
    @PostMapping
    public Result<?> submitReview(@RequestBody Review review, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        review.setUserId(userId);
        reviewService.submitReview(review);
        return Result.success("评价成功");
    }

    @Operation(summary = "获取活动的评价列表")
    @GetMapping("/activity/{activityId}")
    public Result<Page<Review>> getActivityReviews(
            @PathVariable Long activityId,
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Page<Review> page = reviewService.getActivityReviews(activityId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "获取我的评价列表")
    @GetMapping("/my")
    public Result<Page<Review>> getMyReviews(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        Page<Review> page = reviewService.getMyReviews(userId, pageNum, pageSize);
        return Result.success(page);
    }

    @Operation(summary = "删除我的评价")
    @DeleteMapping("/{id}")
    public Result<?> deleteReview(@PathVariable Long id, HttpServletRequest request) {
        Long userId = getUserIdFromToken(request);
        reviewService.deleteReview(id, userId);
        return Result.success("删除成功");
    }

    @Operation(summary = "获取活动平均评分")
    @GetMapping("/activity/{activityId}/rating")
    public Result<Double> getAverageRating(@PathVariable Long activityId) {
        Double rating = reviewService.getAverageRating(activityId);
        return Result.success(rating);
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
