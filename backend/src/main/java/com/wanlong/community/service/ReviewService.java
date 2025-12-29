package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.Review;

/**
 * 活动评价服务接口
 * 
 * @author Wanlong Community
 */
public interface ReviewService {

    /**
     * 提交活动评价
     */
    void submitReview(Review review);

    /**
     * 获取活动的评价列表
     */
    Page<Review> getActivityReviews(Long activityId, Integer pageNum, Integer pageSize);

    /**
     * 获取我的评价列表
     */
    Page<Review> getMyReviews(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 删除评价
     */
    void deleteReview(Long id, Long userId);

    /**
     * 获取活动的平均评分
     */
    Double getAverageRating(Long activityId);
}
