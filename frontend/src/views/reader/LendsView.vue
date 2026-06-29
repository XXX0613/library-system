<script setup>
import { ref, onMounted, reactive } from 'vue'
import { lendApi } from '@/api/lend'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, limit: 10 })

// 后端 backType 状态映射（与 LendList.java 常量一致）
// 0=PENDING审核中, 1=BORROWED借出, 2=REJECTED已拒绝, 3=RETURNED已归还, 4=OVERDUE逾期, 5=DAMAGED损坏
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
    const res = await lendApi.getByReader(authStore.userId, queryParams)
    if (res.code === 0) { tableData.value = res.data; total.value = res.count || 0 }
  } catch (err) { console.error('加载借阅记录失败:', err) }
  finally { loading.value = false }
}

const handlePageChange = (page) => { queryParams.page = page; loadData() }

onMounted(loadData)
</script>

<template>
  <div class="reader-lends">
    <el-card>
      <!-- 状态图例 -->
      <div class="legend-bar">
        <span class="legend-label">状态说明：</span>
        <el-tag type="info" size="small">审核中</el-tag>
        <el-tag type="warning" size="small">借出</el-tag>
        <el-tag type="success" size="small">已归还</el-tag>
        <el-tag type="danger" size="small">逾期</el-tag>
      </div>

      <el-table :data="tableData" stripe v-loading="loading" :empty-text="tableData.length === 0 ? '暂无借阅记录' : ''">
        <el-table-column prop="bookTitle" label="图书名称" min-width="180" />
        <el-table-column label="借阅日期" width="120">
          <template #default="{ row }">
            <span>{{ row.lendDate ? row.lendDate.substring(0, 10) : '-' }}</span>
          </template>
        </el-table-column>
        <el-table-column label="应还日期" width="120">
          <template #default="{ row }">
            <span :style="{ color: row.status === 4 ? '#F56C6C' : '', fontWeight: row.status === 4 ? 'bold' : '' }">
              {{ row.shouldBackDate ? row.shouldBackDate.substring(0, 10) : '-' }}
            </span>
          </template>
        </el-table-column>
        <el-table-column label="实际归还" width="120">
          <template #default="{ row }">
            <span v-if="row.backDate">{{ row.backDate.substring(0, 10) }}</span>
            <span v-else-if="row.status === 3 || row.status === 5">-</span>
            <el-tag v-else type="warning" size="small">未归还</el-tag>
          </template>
        </el-table-column>
        <el-table-column label="状态" width="90">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" size="small">
              {{ getStatusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column prop="fineAmount" label="罚款" width="80">
          <template #default="{ row }">
            <span :style="{ color: row.fineAmount > 0 ? '#F56C6C' : '' }">
              {{ row.fineAmount > 0 ? '¥' + row.fineAmount.toFixed(2) : '-' }}
            </span>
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
.legend-bar {
  margin-bottom: 12px;
  display: flex;
  align-items: center;
  gap: 8px;
}
.legend-label {
  font-size: 12px;
  color: #909399;
  margin-right: 4px;
}
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>