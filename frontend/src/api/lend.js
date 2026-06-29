import request from '@/utils/request'

export const lendApi = {
  // 借阅列表
  getList(params) {
    return request.get('/lend/list', { params })
  },

  // 读者借阅记录
  getByReader(readerId, params) {
    return request.get(`/lend/listByReader/${readerId}`, { params })
  },

  // 图书借阅记录
  getByBook(bookId) {
    return request.get(`/lend/listByBook/${bookId}`)
  },

  // 未还记录
  getUnreturned(readerId) {
    return request.get(`/lend/unreturned/${readerId}`)
  },

  // 逾期记录
  getOverdue(params) {
    return request.get('/lend/overdue', { params })
  },

  // 借阅详情
  getById(id) {
    return request.get(`/lend/${id}`)
  },

  // 读者查看借阅详情
  getDetailForReader(id) {
    return request.get(`/lend/detailForReader/${id}`)
  },

  // 删除
  delete(id) {
    return request.delete(`/lend/${id}`)
  },

  // 借书（超时设为60秒，因为涉及DB锁+缓存操作）
  borrow(params) {
    return request.post('/lend/borrow', null, { params, timeout: 60000 })
  },

  // 批量借书
  borrowBatch(readerId, bookIds, borrowDays) {
    return request.post('/lend/borrowBatch', bookIds, {
      params: { readerId, borrowDays },
      timeout: 60000
    })
  },

  // 审核借书
  audit(lendId, status, remarks) {
    return request.post(`/lend/audit/${lendId}`, null, { params: { status, remarks } })
  },

  // 还书
  returnBook(lendId) {
    return request.post(`/lend/return/${lendId}`)
  },

  // 报告损坏
  reportDamage(lendId, remarks) {
    return request.post(`/lend/reportDamage/${lendId}`, null, {
      params: { remarks }
    })
  },

  // 延期
  extend(lendId, days) {
    return request.post(`/lend/extend/${lendId}`, null, { params: { days } })
  },

  // 统计
  getStatistics() {
    return request.get('/lend/statistics')
  },

  // 清除所有
  clearAll() {
    return request.post('/lend/clearAll')
  }
}