import axios from 'axios'
import { ElMessage } from 'element-plus'
import Cookies from 'js-cookie'

// 创建axios实例
const request = axios.create({
    baseURL: 'http://localhost:8080/api',
    timeout: 10000
})

// 请求拦截器
request.interceptors.request.use(
    config => {
        // 添加Token
        const token = Cookies.get('token')
        if (token) {
            config.headers['Authorization'] = `Bearer ${token}`
        }
        return config
    },
    error => {
        console.error('请求错误:', error)
        return Promise.reject(error)
    }
)

// 响应拦截器
request.interceptors.response.use(
    response => {
        const res = response.data

        // 调试：打印响应数据
        console.log('响应数据:', res)

        // 请求成功
        if (res.code === 200) {
            // 如果data是分页对象（包含records和total），返回完整对象
            if (res.data && res.data.records !== undefined) {
                console.log('返回分页数据:', res.data)
                return res.data
            }
            // 否则只返回data
            console.log('返回普通数据:', res.data)
            return res.data
        }

        // 业务错误
        ElMessage.error(res.message || '请求失败')
        return Promise.reject(new Error(res.message || '请求失败'))
    },
    error => {
        console.error('响应错误:', error)

        if (error.response) {
            const { status } = error.response
            if (status === 401) {
                ElMessage.error('登录已过期，请重新登录')
                Cookies.remove('token')
                window.location.href = '/login'
            } else if (status === 403) {
                ElMessage.error('没有权限访问')
            } else {
                ElMessage.error(error.response.data.message || '服务器错误')
            }
        } else {
            ElMessage.error('网络连接失败')
        }

        return Promise.reject(error)
    }
)

export default request
