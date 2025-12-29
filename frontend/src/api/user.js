import request from '@/utils/request'

/**
 * 用户登录
 */
export function login(data) {
    return request({
        url: '/v1/auth/login',
        method: 'post',
        data
    })
}

/**
 * 用户注册
 */
export function register(data) {
    return request({
        url: '/v1/auth/register',
        method: 'post',
        data
    })
}

/**
 * 获取用户信息
 */
export function getUserInfo() {
    return request({
        url: '/v1/users/info',
        method: 'get'
    })
}

// ========== 用户管理接口 ==========

/**
 * 获取用户列表（管理员）
 */
export function getUserList(params) {
    return request({
        url: '/v1/admin/users',
        method: 'get',
        params
    })
}

/**
 * 获取用户详情
 */
export function getUserDetail(id) {
    return request({
        url: `/v1/admin/users/${id}`,
        method: 'get'
    })
}

/**
 * 更新用户信息
 */
export function updateUser(id, data) {
    return request({
        url: `/v1/admin/users/${id}`,
        method: 'put',
        data
    })
}

/**
 * 更新用户状态
 */
export function updateUserStatus(id, status) {
    return request({
        url: `/v1/admin/users/${id}/status`,
        method: 'patch',
        params: { status }
    })
}

/**
 * 分配角色
 */
export function assignRole(id, roleId) {
    return request({
        url: `/v1/admin/users/${id}/role`,
        method: 'patch',
        params: { roleId }
    })
}
