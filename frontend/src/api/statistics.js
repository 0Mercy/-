import request from '@/utils/request'

/**
 * 获取概览统计
 */
export function getOverviewStatistics() {
    return request({
        url: '/v1/statistics/overview',
        method: 'get'
    })
}

/**
 * 获取活动状态分布
 */
export function getActivityStatusDistribution() {
    return request({
        url: '/v1/statistics/activity-status',
        method: 'get'
    })
}

/**
 * 获取分类活动统计
 */
export function getCategoryActivityCount() {
    return request({
        url: '/v1/statistics/category-activity',
        method: 'get'
    })
}

/**
 * 获取最近7天注册用户数
 */
export function getRecentUserRegistrations() {
    return request({
        url: '/v1/statistics/recent-users',
        method: 'get'
    })
}

/**
 * 获取最近活动列表
 */
export function getRecentActivities() {
    return request({
        url: '/v1/statistics/recent-activities',
        method: 'get'
    })
}
