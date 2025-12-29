import request from '@/utils/request'

/**
 * 获取我的积分
 */
export function getMyPoints() {
    return request({
        url: '/v1/points/my',
        method: 'get'
    })
}

/**
 * 获取积分记录
 */
export function getPointsRecords(params) {
    return request({
        url: '/v1/points/records',
        method: 'get',
        params
    })
}

/**
 * 获取积分排行榜
 */
export function getPointsRanking(limit = 10) {
    return request({
        url: '/v1/points/ranking',
        method: 'get',
        params: { limit }
    })
}

/**
 * 获取我的勋章
 */
export function getMyBadges() {
    return request({
        url: '/v1/points/badges',
        method: 'get'
    })
}

/**
 * 获取等级名称
 */
export function getLevelName(level) {
    return request({
        url: `/v1/points/level-name/${level}`,
        method: 'get'
    })
}
