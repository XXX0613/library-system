import request from '@/utils/request'

export const readerApi = {
  // 登录（兼容旧接口）
  login(readerNumber, password) {
    return request.post('/reader/login', null, { params: { readerNumber, password } })
  },

  // 注册
  register(data) {
    return request.post('/reader/register', data)
  },

  // 获取当前读者信息
  getCurrentUser() {
    return request.get('/reader/currentUser')
  },

  // 读者列表
  getList(params) {
    return request.get('/reader/list', { params })
  },

  // 搜索读者
  search(keyword, params) {
    return request.get('/reader/search', { params: { keyword, ...params } })
  },

  // 获取读者详情
  getById(id) {
    return request.get(`/reader/${id}`)
  },

  // 修改读者信息
  update(data) {
    return request.post('/reader/update', data)
  },

  // 删除读者
  delete(id) {
    return request.delete(`/reader/${id}`)
  },

  // 修改密码
  updatePassword(id, oldPassword, newPassword) {
    return request.post('/reader/updatePassword', null, {
      params: { id, oldPassword, newPassword }
    })
  },

  // 支付罚款
  payFine(readerId, amount) {
    return request.post('/reader/payFine', null, {
      params: { readerId, amount }
    })
  },

  // 上传头像
  uploadAvatar(file) {
    const formData = new FormData()
    formData.append('file', file)
    return request.post('/reader/uploadAvatar', formData, {
      headers: { 'Content-Type': 'multipart/form-data' }
    })
  },

  // 登出
  logout() {
    return request.post('/reader/logout')
  }
}