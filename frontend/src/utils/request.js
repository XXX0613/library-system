import axios from 'axios'
import { ElMessage } from 'element-plus'

// 创建 Axios 实例（普通接口超时30秒）
const request = axios.create({
  baseURL: '/api',
  timeout: 30000
})

// 请求拦截器：自动添加 Authorization Header
request.interceptors.request.use(
  (config) => {
    const token = localStorage.getItem('accessToken')
    if (token) {
      config.headers['Authorization'] = `Bearer ${token}`
    }
    return config
  },
  (error) => {
    return Promise.reject(error)
  }
)

// 响应拦截器：统一处理错误
request.interceptors.response.use(
  (response) => {
    const res = response.data

    // 如果返回的不是标准 ApiResponse 格式，直接返回
    if (res.code === undefined) {
      return response
    }

    // 业务成功
    if (res.code === 0) {
      return res
    }

    // 未登录或 Token 过期
    if (res.code === 401) {
      localStorage.removeItem('accessToken')
      localStorage.removeItem('refreshToken')
      localStorage.removeItem('userInfo')
      ElMessage.error(res.msg || '登录已过期，请重新登录')
      // 跳转登录页（避免重复跳转）
      if (window.location.pathname !== '/login') {
        window.location.href = '/login'
      }
      return Promise.reject(new Error(res.msg || '未登录'))
    }

    // 其他业务错误
    ElMessage.error(res.msg || '请求失败')
    return Promise.reject(new Error(res.msg || '请求失败'))
  },
  (error) => {
    if (error.response) {
      const { status } = error.response
      if (status === 401) {
        localStorage.removeItem('accessToken')
        localStorage.removeItem('refreshToken')
        localStorage.removeItem('userInfo')
        if (window.location.pathname !== '/login') {
          window.location.href = '/login'
        }
      }
      ElMessage.error(`请求错误: ${status}`)
    } else if (error.message.includes('timeout')) {
      ElMessage.warning('请求超时，但操作可能已完成，请刷新页面查看状态')
    } else {
      ElMessage.error('网络错误，请检查网络连接')
    }
    return Promise.reject(error)
  }
)

export default request