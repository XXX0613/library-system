import request from '@/utils/request'

export const authApi = {
  // 统一登录
  login(data) {
    return request.post('/auth/login', data)
  },

  // 刷新 Token
  refreshToken(refreshToken) {
    return request.post('/auth/refresh', { refreshToken })
  },

  // 获取当前用户信息
  getCurrentUser() {
    return request.get('/auth/currentUser')
  }
}