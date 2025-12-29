import request from '@/utils/request'

/**
 * 获取公告列表
 */
export function getAnnouncementList(params) {
    return request({
        url: '/v1/announcements',
        method: 'get',
        params
    })
}

/**
 * 获取公告详情
 */
export function getAnnouncementDetail(id) {
    return request({
        url: `/v1/announcements/${id}`,
        method: 'get'
    })
}

/**
 * 获取最新公告
 */
export function getLatestAnnouncements(limit = 5) {
    return request({
        url: '/v1/announcements/latest',
        method: 'get',
        params: { limit }
    })
}

/**
 * 获取置顶公告
 */
export function getTopAnnouncements(limit = 3) {
    return request({
        url: '/v1/announcements/top',
        method: 'get',
        params: { limit }
    })
}

/**
 * 创建公告（管理员）
 */
export function createAnnouncement(data) {
    return request({
        url: '/v1/announcements',
        method: 'post',
        data
    })
}

/**
 * 更新公告（管理员）
 */
export function updateAnnouncement(id, data) {
    return request({
        url: `/v1/announcements/${id}`,
        method: 'put',
        data
    })
}

/**
 * 删除公告（管理员）
 */
export function deleteAnnouncement(id) {
    return request({
        url: `/v1/announcements/${id}`,
        method: 'delete'
    })
}
