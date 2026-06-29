import request from '@/utils/request'

export const bookApi = {
  // 图书列表
  getList(params) {
    return request.get('/book/list', { params })
  },

  // 按类型查询
  getByType(typeId, params) {
    return request.get(`/book/listByType/${typeId}`, { params })
  },

  // 搜索图书
  search(keyword, params) {
    return request.get('/book/search', { params: { keyword, ...params } })
  },

  // 获取图书详情
  getById(id) {
    return request.get(`/book/${id}`)
  },

  // 添加图书
  add(data) {
    return request.post('/book/add', data)
  },

  // 修改图书
  update(data) {
    return request.post('/book/update', data)
  },

  // 删除图书
  delete(id) {
    return request.delete(`/book/${id}`)
  },

  // 批量删除
  deleteBatch(ids) {
    return request.post('/book/deleteBatch', ids)
  },

  // 分类统计
  getStatistics() {
    return request.get('/book/statistics')
  }
}