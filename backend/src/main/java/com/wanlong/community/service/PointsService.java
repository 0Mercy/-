package com.wanlong.community.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.PointsRecord;
import com.wanlong.community.entity.UserBadge;
import com.wanlong.community.entity.UserPoints;

import java.util.List;

/**
 * 积分服务接口
 */
public interface PointsService {

    /**
     * 获取用户积分信息
     */
    UserPoints getUserPoints(Long userId);

    /**
     * 添加积分
     */
    void addPoints(Long userId, String ruleCode, Long relatedId, String description);

    /**
     * 获取积分记录
     */
    Page<PointsRecord> getPointsRecords(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 获取积分排行榜
     */
    List<UserPoints> getRanking(int limit);

    /**
     * 获取用户勋章
     */
    List<UserBadge> getUserBadges(Long userId);

    /**
     * 检查并颁发勋章
     */
    void checkAndAwardBadges(Long userId);

    /**
     * 初始化用户积分（注册时调用）
     */
    void initUserPoints(Long userId);
}
