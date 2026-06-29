<script setup>
import { ref, onMounted, reactive } from 'vue'
import { lendApi } from '@/api/lend'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)

const queryParams = reactive({
  page: 1, limit: 10, readerName: '', bookName: '', status: null
})

// 后端 backType 状态映射（与 LendList.java 一致）
// 0=PENDING, 1=BORROWED, 2=REJECTED, 3=RETURNED, 4=OVERDUE, 5=DAMAGED
const statusOptions = [
  { label: '全部', value: null },
  { label: '审核中', value: 0 },
  { label: '借出', value: 1 },
  { label: '已拒绝', value: 2 },
  { label: '已归还', value: 3 },
  { label: '逾期', value: 4 },
  { label: '损坏', value: 5 }
]

const getStatusTag = (status) => {
  const map = {
    0: { type: 'info', text: '审核中' },
    1: { type: 'warning', text: '借出' },
    2: { type: 'danger', text: '已拒绝' },
    3: { type: 'success', text: '已归还' },
    4: { type: 'danger', text: '逾期' },
    5: { type: 'danger', text: '损坏' }
  }
  const s = map[status]
  return s || { type: 'info', text: '未知' }
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await lendApi.getList(queryParams)
    if (res.code === 0) {
      tableData.value = res.data
      total.value = res.count || 0
    }
  } catch (err) { console.error('加载借阅列表失败:', err) }
  finally { loading.value = false }
}

const handleSearch = () => { queryParams.page = 1; loadData() }
const handlePageChange = (page) => { queryParams.page = page; loadData() }

const handleReturn = async (row) => {
  try {
    await ElMessageBox.confirm(`确定归还《${row.bookName}》吗？`, '确认', { type: 'warning' })
    await lendApi.returnBook(row.id)
    ElMessage.success('还书成功')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('还书失败:', err) }
}

const handleAudit = async (row, status) => {
  const actionText = status === 1 ? '同意借阅' : '拒绝借阅'
  try {
    await ElMessageBox.confirm(`确定${actionText}吗？`, '审核确认', { type: 'warning' })
    await lendApi.audit(row.id, status, '')
    ElMessage.success('审核完成')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('审核失败:', err) }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该记录吗？', '警告', { type: 'warning' })
    await lendApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

onMounted(loadData)
</script>

<template>
  <div class="lends-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="读者">
          <el-input v-model="queryParams.readerName" placeholder="读者姓名" clearable />
        </el-form-item>
        <el-form-item label="图书">
          <el-input v-model="queryParams.bookName" placeholder="图书名称" clearable />
        </el-form-item>
        <el-form-item label="状态">
          <el-select v-model="queryParams.status" placeholder="全部">
            <el-option v-for="opt in statusOptions" :key="opt.value" :label="opt.label" :value="opt.value" />
          </el-select>
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="bookName" label="图书" min-width="150" />
        <el-table-column prop="readerName" label="借阅人" width="100" />
        <el-table-column label="借书日期" width="110">
          <template #default="{ row }">{{ row.lendDate?.substring(0, 10) || '-' }}</template>
        </el-table-column>
        <el-table-column label="应还日期" width="110">
          <template #default="{ row }">{{ row.shouldBackDate?.substring(0, 10) || '-' }}</template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" size="small">
              {{ getStatusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="操作" width="220" fixed="right">
          <template #default="{ row }">
            <template v-if="row.status === 0">
              <el-button type="success" size="small" @click="handleAudit(row, 1)">同意</el-button>
              <el-button type="danger" size="small" @click="handleAudit(row, 2)">拒绝</el-button>
            </template>
            <el-button v-if="row.status === 1 || row.status === 4" type="primary" size="small" @click="handleReturn(row)">还书</el-button>
            <el-button type="danger" size="small" @click="handleDelete(row)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
      <div class="pagination-wrapper">
        <el-pagination
          v-model:current-page="queryParams.page" :page-size="queryParams.limit"
          :total="total" layout="total, prev, pager, next" @current-change="handlePageChange"
        />
      </div>
    </el-card>
  </div>
</template>

<style scoped>
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>