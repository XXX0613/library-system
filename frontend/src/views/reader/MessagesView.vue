<script setup>
import { ref, onMounted, reactive } from 'vue'
import { useAuthStore } from '@/stores/auth'
import axios from 'axios'

const authStore = useAuthStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, limit: 10 })
const detailVisible = ref(false)
const detailMsg = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await axios.get(`/api/message/list/${authStore.userId}`, {
      params: queryParams
    })
    if (res.data.code === 0) {
      tableData.value = res.data.data
      total.value = res.data.count || 0
    }
  } catch (err) { console.error('加载消息失败:', err) }
  finally { loading.value = false }
}

const handlePageChange = (page) => { queryParams.page = page; loadData() }

const handleRead = async (row) => {
  try {
    detailMsg.value = row
    detailVisible.value = true
    if (!row.isRead) {
      await axios.post(`/api/message/read/${row.id}`)
      row.isRead = true
    }
  } catch (err) { console.error('标记已读失败:', err) }
}

const handleDelete = async (row) => {
  try {
    await axios.delete(`/api/message/${row.id}`)
    loadData()
  } catch (err) { console.error('删除失败:', err) }
}

onMounted(loadData)
</script>

<template>
  <div class="reader-messages">
    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column label="" width="50">
          <template #default="{ row }">
            <el-icon v-if="!row.isRead" color="#409EFF"><WarningFilled /></el-icon>
          </template>
        </el-table-column>
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column prop="content" label="内容" min-width="300" show-overflow-tooltip />
        <el-table-column label="时间" width="160">
          <template #default="{ row }">{{ row.createTime?.substring(0, 16) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="140">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleRead(row)">查看</el-button>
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

    <el-dialog v-model="detailVisible" title="消息详情" width="480px">
      <template v-if="detailMsg">
        <h3>{{ detailMsg.title }}</h3>
        <p style="color:#909399;font-size:13px;">{{ detailMsg.createTime?.substring(0, 16) }}</p>
        <div style="margin-top:16px;line-height:1.8;">{{ detailMsg.content }}</div>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>