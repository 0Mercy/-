import request from '@/utils/request'

/**
 * 获取活动列表（分页）
 */
export function getActivityList(params) {
    return request({
        url: '/v1/activities',
        method: 'get',
        params
    })
}

/**
 * 获取活动详情
 */
export function getActivityDetail(id) {
    return request({
        url: `/v1/activities/${id}`,
        method: 'get'
    })
}

/**
 * 创建活动
 */
export function createActivity(data) {
    return request({
        url: '/v1/activities',
        method: 'post',
        data
    })
}

/**
 * 更新活动
 */
export function updateActivity(id, data) {
    return request({
        url: `/v1/activities/${id}`,
        method: 'put',
        data
    })
}

/**
 * 删除活动
 */
export function deleteActivity(id) {
    return request({
        url: `/v1/activities/${id}`,
        method: 'delete'
    })
}

// ========== 活动审批相关 ==========

/**
 * 审批活动（旧接口，保留兼容）
 */
export function approveActivity(id, approved, reason) {
    return request({
        url: `/v1/activities/${id}/approve`,
        method: 'patch',
        params: { approved, reason }
    })
}

/**
 * 审核活动（新接口）
 */
export function auditActivity(id, auditStatus, auditRemark) {
    return request({
        url: `/v1/activities/${id}/audit`,
        method: 'post',
        params: {
            auditStatus,
            auditRemark
        }
    })
}

/**
 * 获取我创建的活动
 */
export function getMyActivities(params) {
    return request({
        url: '/v1/activities/my',
        method: 'get',
        params
    })
}

/**
 * 获取待审批的活动列表
 */
export function getPendingActivities(params) {
    return request({
        url: '/v1/activities/pending',
        method: 'get',
        params
    })
}
