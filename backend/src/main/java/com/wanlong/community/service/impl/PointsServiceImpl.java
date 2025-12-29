package com.wanlong.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.wanlong.community.entity.*;
import com.wanlong.community.mapper.*;
import com.wanlong.community.service.PointsService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 积分服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PointsServiceImpl implements PointsService {

    private final UserPointsMapper userPointsMapper;
    private final PointsRecordMapper pointsRecordMapper;
    private final PointsRuleMapper pointsRuleMapper;
    private final UserBadgeMapper userBadgeMapper;
    private final RegistrationMapper registrationMapper;

    // 等级所需积分
    private static final int[] LEVEL_POINTS = { 0, 100, 300, 600, 1000 };

    @Override
    public UserPoints getUserPoints(Long userId) {
        LambdaQueryWrapper<UserPoints> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserPoints::getUserId, userId);
        UserPoints userPoints = userPointsMapper.selectOne(wrapper);

        if (userPoints == null) {
            // 如果不存在，初始化
            initUserPoints(userId);
            userPoints = userPointsMapper.selectOne(wrapper);
        }

        return userPoints;
    }

    @Override
    @Transactional
    public void addPoints(Long userId, String ruleCode, Long relatedId, String description) {
        // 获取积分规则
        LambdaQueryWrapper<PointsRule> ruleWrapper = new LambdaQueryWrapper<>();
        ruleWrapper.eq(PointsRule::getRuleCode, ruleCode)
                .eq(PointsRule::getStatus, 1);
        PointsRule rule = pointsRuleMapper.selectOne(ruleWrapper);

        if (rule == null) {
            log.warn("积分规则不存在或已禁用: {}", ruleCode);
            return;
        }

        // 获取或创建用户积分记录
        UserPoints userPoints = getUserPoints(userId);

        // 更新积分
        userPoints.setTotalPoints(userPoints.getTotalPoints() + rule.getPoints());
        userPoints.setAvailablePoints(userPoints.getAvailablePoints() + rule.getPoints());
        userPoints.setUpdateTime(LocalDateTime.now());

        // 检查升级
        checkAndUpgradeLevel(userPoints);

        userPointsMapper.updateById(userPoints);

        // 记录积分变动
        PointsRecord record = new PointsRecord();
        record.setUserId(userId);
        record.setPoints(rule.getPoints());
        record.setType(ruleCode);
        record.setDescription(description != null ? description : rule.getRuleName());
        record.setRelatedId(relatedId);
        record.setCreateTime(LocalDateTime.now());

        pointsRecordMapper.insert(record);

        log.info("用户{}获得{}积分，原因：{}", userId, rule.getPoints(), rule.getRuleName());

        // 检查是否可以获得勋章
        checkAndAwardBadges(userId);
    }

    @Override
    public Page<PointsRecord> getPointsRecords(Long userId, Integer pageNum, Integer pageSize) {
        Page<PointsRecord> page = new Page<>(pageNum, pageSize);
        LambdaQueryWrapper<PointsRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(PointsRecord::getUserId, userId)
                .orderByDesc(PointsRecord::getCreateTime);

        return pointsRecordMapper.selectPage(page, wrapper);
    }

    @Override
    public List<UserPoints> getRanking(int limit) {
        return userPointsMapper.getRanking(limit);
    }

    @Override
    public List<UserBadge> getUserBadges(Long userId) {
        LambdaQueryWrapper<UserBadge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBadge::getUserId, userId)
                .orderByDesc(UserBadge::getObtainTime);

        return userBadgeMapper.selectList(wrapper);
    }

    @Override
    @Transactional
    public void checkAndAwardBadges(Long userId) {
        // 检查"初次参与"勋章
        checkFirstActivityBadge(userId);

        // 检查"活动达人"勋章
        checkActivityMasterBadge(userId);

        // 其他勋章检查...
    }

    @Override
    @Transactional
    public void initUserPoints(Long userId) {
        UserPoints userPoints = new UserPoints();
        userPoints.setUserId(userId);
        userPoints.setTotalPoints(0);
        userPoints.setAvailablePoints(0);
        userPoints.setLevel(1);
        userPoints.setCreateTime(LocalDateTime.now());
        userPoints.setUpdateTime(LocalDateTime.now());

        userPointsMapper.insert(userPoints);
    }

    /**
     * 检查并升级等级
     */
    private void checkAndUpgradeLevel(UserPoints userPoints) {
        int totalPoints = userPoints.getTotalPoints();
        int newLevel = 1;

        for (int i = LEVEL_POINTS.length - 1; i >= 0; i--) {
            if (totalPoints >= LEVEL_POINTS[i]) {
                newLevel = i + 1;
                break;
            }
        }

        if (newLevel > userPoints.getLevel()) {
            log.info("用户{}等级提升：{} -> {}", userPoints.getUserId(), userPoints.getLevel(), newLevel);
            userPoints.setLevel(newLevel);
        }
    }

    /**
     * 检查"初次参与"勋章
     */
    private void checkFirstActivityBadge(Long userId) {
        String badgeCode = "FIRST_ACTIVITY";

        // 检查是否已有此勋章
        if (hasBadge(userId, badgeCode)) {
            return;
        }

        // 检查是否有参加活动的记录
        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId)
                .eq(Registration::getStatus, "APPROVED");
        Long count = registrationMapper.selectCount(wrapper);

        if (count > 0) {
            awardBadge(userId, badgeCode, "初次参与", "🎉");
        }
    }

    /**
     * 检查"活动达人"勋章
     */
    private void checkActivityMasterBadge(Long userId) {
        String badgeCode = "ACTIVITY_MASTER";

        if (hasBadge(userId, badgeCode)) {
            return;
        }

        LambdaQueryWrapper<Registration> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Registration::getUserId, userId)
                .eq(Registration::getStatus, "APPROVED");
        Long count = registrationMapper.selectCount(wrapper);

        if (count >= 10) {
            awardBadge(userId, badgeCode, "活动达人", "🏆");
        }
    }

    /**
     * 检查是否已有勋章
     */
    private boolean hasBadge(Long userId, String badgeCode) {
        LambdaQueryWrapper<UserBadge> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserBadge::getUserId, userId)
                .eq(UserBadge::getBadgeCode, badgeCode);
        return userBadgeMapper.selectCount(wrapper) > 0;
    }

    /**
     * 颁发勋章
     */
    private void awardBadge(Long userId, String badgeCode, String badgeName, String badgeIcon) {
        UserBadge badge = new UserBadge();
        badge.setUserId(userId);
        badge.setBadgeCode(badgeCode);
        badge.setBadgeName(badgeName);
        badge.setBadgeIcon(badgeIcon);
        badge.setObtainTime(LocalDateTime.now());

        userBadgeMapper.insert(badge);
        log.info("用户{}获得勋章：{}", userId, badgeName);
    }
}
