import request from '@/utils/request'

export const typeApi = {
  // 分类列表（分页）
  getList(params) {
    return request.get('/type/list', { params })
  },

  // 所有分类（不分页）
  listAll() {
    return request.get('/type/listAll')
  },

  // 分类详情
  getById(id) {
    return request.get(`/type/${id}`)
  },

  // 添加分类
  add(data) {
    return request.post('/type/add', data)
  },

  // 修改分类
  update(data) {
    return request.post('/type/update', data)
  },

  // 删除分类
  delete(id) {
    return request.delete(`/type/${id}`)
  },

  // 批量删除
  deleteBatch(ids) {
    return request.post('/type/deleteBatch', ids)
  }
}