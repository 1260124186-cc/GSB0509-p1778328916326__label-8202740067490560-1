import axios from 'axios'
import { ElMessage } from 'element-plus'

const instance = axios.create({
    baseURL: import.meta.env.VITE_API_BASE_URL || '/api',
    timeout: 10000
})

// 请求拦截器
instance.interceptors.request.use(
    config => {
        const token = localStorage.getItem('token')
        if (token) {
            config.headers.Authorization = `Bearer ${token}`
        }
        return config
    },
    error => {
        return Promise.reject(error)
    }
)

// 响应拦截器
instance.interceptors.response.use(
    response => {
        return response.data
    },
    error => {
        const message = error.response?.data?.message || '网络错误，请稍后重试'
        ElMessage.error(message)
        return Promise.reject(error)
    }
)

export default instance
