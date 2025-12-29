import { defineStore } from 'pinia'
import Cookies from 'js-cookie'

export const useUserStore = defineStore('user', {
    state: () => ({
        token: Cookies.get('token') || '',
        userInfo: JSON.parse(localStorage.getItem('userInfo') || '{}')
    }),

    actions: {
        // 设置Token
        setToken(token) {
            this.token = token
            Cookies.set('token', token, { expires: 7 })
        },

        // 设置用户信息
        setUserInfo(userInfo) {
            this.userInfo = userInfo
            localStorage.setItem('userInfo', JSON.stringify(userInfo))
        },

        // 退出登录
        logout() {
            this.token = ''
            this.userInfo = {}
            Cookies.remove('token')
            localStorage.removeItem('userInfo')
        }
    },

    getters: {
        isLogin: (state) => !!state.token && !!state.userInfo.userId
    }
})
