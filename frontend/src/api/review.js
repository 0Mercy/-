import request from '@/utils/request'

/**
 * 提交活动评价
 */
export function submitReview(data) {
    return request({
        url: '/v1/reviews',
        method: 'post',
        data
    })
}

/**
 * 获取活动的评价列表
 */
export function getActivityReviews(activityId, params) {
    return request({
        url: `/v1/reviews/activity/${activityId}`,
        method: 'get',
        params
    })
}

/**
 * 获取我的评价列表
 */
export function getMyReviews(params) {
    return request({
        url: '/v1/reviews/my',
        method: 'get',
        params
    })
}

/**
 * 删除评价
 */
export function deleteReview(id) {
    return request({
        url: `/v1/reviews/${id}`,
        method: 'delete'
    })
}

/**
 * 获取活动平均评分
 */
export function getAverageRating(activityId) {
    return request({
        url: `/v1/reviews/activity/${activityId}/rating`,
        method: 'get'
    })
}

/**
 * 更新个人资料
 */
export function updateProfile(data) {
    return request({
        url: '/v1/admin/users/profile',
        method: 'put',
        data
    })
}
