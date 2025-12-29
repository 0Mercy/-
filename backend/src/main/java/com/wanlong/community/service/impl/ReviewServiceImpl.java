package com.wanlong.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.common.exception.BusinessException;
import com.wanlong.community.entity.Review;
import com.wanlong.community.entity.User;
import com.wanlong.community.mapper.ReviewMapper;
import com.wanlong.community.mapper.UserMapper;
import com.wanlong.community.service.PointsService;
import com.wanlong.community.service.ReviewService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 活动评价服务实现类
 * 
 * @author Wanlong Community
 */
@Service
public class ReviewServiceImpl implements ReviewService {

    @Autowired
    private ReviewMapper reviewMapper;

    @Autowired
    private UserMapper userMapper;

    @Autowired
    private PointsService pointsService;

    @Override
    public void submitReview(Review review) {
        // 检查用户是否已经评价过该活动
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getActivityId, review.getActivityId())
                .eq(Review::getUserId, review.getUserId());
        Long count = reviewMapper.selectCount(wrapper);

        if (count > 0) {
            throw new BusinessException("您已经评价过该活动");
        }

        reviewMapper.insert(review);

        // 评价成功后增加积分
        try {
            pointsService.addPoints(review.getUserId(), "REVIEW", review.getId(), "发表活动评价");
        } catch (Exception e) {
            // 积分增加失败不影响评价功能
        }
    }

    @Override
    public Page<Review> getActivityReviews(Long activityId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getActivityId, activityId)
                .orderByDesc(Review::getCreateTime);

        Page<Review> result = reviewMapper.selectPage(page, wrapper);

        // 填充用户信息
        List<Review> records = result.getRecords();
        for (Review review : records) {
            User user = userMapper.selectById(review.getUserId());
            if (user != null) {
                review.setUserName(user.getNickname() != null ? user.getNickname() : user.getRealName());
                review.setUserAvatar(user.getAvatar());
            }
        }

        return result;
    }

    @Override
    public Page<Review> getMyReviews(Long userId, Integer pageNum, Integer pageSize) {
        Page<Review> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getUserId, userId)
                .orderByDesc(Review::getCreateTime);

        return reviewMapper.selectPage(page, wrapper);
    }

    @Override
    public void deleteReview(Long id, Long userId) {
        Review review = reviewMapper.selectById(id);
        if (review == null) {
            throw new BusinessException("评价不存在");
        }

        if (!review.getUserId().equals(userId)) {
            throw new BusinessException("无权删除");
        }

        reviewMapper.deleteById(id);
    }

    @Override
    public Double getAverageRating(Long activityId) {
        LambdaQueryWrapper<Review> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Review::getActivityId, activityId);

        List<Review> reviews = reviewMapper.selectList(wrapper);
        if (reviews.isEmpty()) {
            return 0.0;
        }

        double sum = reviews.stream()
                .mapToInt(Review::getRating)
                .sum();
        return sum / reviews.size();
    }
}
