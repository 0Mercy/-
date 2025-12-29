import request from '@/utils/request'

/**
 * 报名活动
 */
export function registerActivity(data) {
    return request({
        url: '/v1/registrations',
        method: 'post',
        data
    })
}

/**
 * 取消报名
 */
export function cancelRegistration(id) {
    return request({
        url: `/v1/registrations/${id}`,
        method: 'delete'
    })
}

/**
 * 我的报名记录
 */
export function getMyRegistrations(params) {
    return request({
        url: '/v1/registrations/my',
        method: 'get',
        params
    })
}

/**
 * 获取活动的报名列表
 */
export function getActivityRegistrations(activityId, params) {
    return request({
        url: `/v1/registrations/activity/${activityId}`,
        method: 'get',
        params
    })
}

/**
 * 审核报名
 */
export function auditRegistration(id, data) {
    return request({
        url: `/v1/registrations/${id}/audit`,
        method: 'patch',
        params: data
    })
}

/**
 * 获取报名详情
 */
export function getRegistrationDetail(id) {
    return request({
        url: `/v1/registrations/${id}`,
        method: 'get'
    })
}
