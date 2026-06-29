import request from '@/utils/request'

export const adminApi = {
  // 登录（兼容旧接口）
  login(username, password) {
    return request.post('/admin/login', null, { params: { username, password } })
  },

  // 获取当前管理员信息
  getCurrentUser() {
    return request.get('/admin/currentUser')
  },

  // 获取统计数据
  getStats() {
    return request.get('/admin/stats')
  },

  // 获取最近借阅
  getRecentLends() {
    return request.get('/admin/recentLends')
  },

  // 管理员列表
  getList(params) {
    return request.get('/admin/list', { params })
  },

  // 添加管理员
  add(data) {
    return request.post('/admin/add', data)
  },

  // 删除管理员
  delete(ids) {
    return request.post('/admin/delete', null, { params: { ids } })
  },

  // 修改密码
  updatePassword(id, oldPassword, newPassword) {
    return request.post('/admin/updatePassword', null, {
      params: { id, oldPassword, newPassword }
    })
  },

  // 更新个人资料
  updateProfile(data) {
    return request.post('/admin/updateProfile', data)
  },

  // 登出
  logout() {
    return request.post('/admin/logout')
  }
}