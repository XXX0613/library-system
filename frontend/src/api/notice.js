import request from '@/utils/request'

export const noticeApi = {
  // 公告列表（全部）
  getList(params) {
    return request.get('/notice/list', { params })
  },

  // 已发布公告
  getPublished(params) {
    return request.get('/notice/published', { params })
  },

  // 公告详情
  getById(id) {
    return request.get(`/notice/${id}`)
  },

  // 添加公告
  add(data) {
    return request.post('/notice/add', data)
  },

  // 修改公告
  update(data) {
    return request.post('/notice/update', data)
  },

  // 删除公告
  delete(id) {
    return request.delete(`/notice/${id}`)
  },

  // 发布公告
  publish(id) {
    return request.post(`/notice/publish/${id}`)
  },

  // 下线公告
  unpublish(id) {
    return request.post(`/notice/unpublish/${id}`)
  },

  // 发送公告（推送给所有读者）
  send(data) {
    return request.post('/admin/announcement/send', data)
  }
}