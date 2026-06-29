<script setup>
import { ref, onMounted } from 'vue'
import { adminApi } from '@/api/admin'

const loading = ref(false)
const stats = ref({
  totalBooks: 0,
  totalReaders: 0,
  borrowStats: null,
  typeStats: null
})
const recentLends = ref([])

const loadData = async () => {
  loading.value = true
  try {
    const [statsRes, lendsRes] = await Promise.all([
      adminApi.getStats(),
      adminApi.getRecentLends()
    ])
    if (statsRes.code === 0) {
      stats.value = statsRes.data
    }
    if (lendsRes.code === 0) {
      recentLends.value = lendsRes.data || []
    }
  } catch (err) {
    console.error('加载数据失败:', err)
  } finally {
    loading.value = false
  }
}

// 后端 backType 状态映射：0=审核中, 1=借出, 2=已拒绝, 3=已归还, 4=逾期, 5=损坏
const getStatusTag = (status) => {
  switch (status) {
    case 0: return { type: 'info', text: '审核中' }
    case 1: return { type: 'warning', text: '借出' }
    case 2: return { type: 'danger', text: '已拒绝' }
    case 3: return { type: 'success', text: '已归还' }
    case 4: return { type: 'danger', text: '逾期' }
    case 5: return { type: 'danger', text: '损坏' }
    default: return { type: 'info', text: '未知' }
  }
}

onMounted(loadData)
</script>

<template>
  <div class="dashboard" v-loading="loading">
    <!-- 统计卡片 -->
    <el-row :gutter="20" class="stat-row">
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #409EFF;">
            <el-icon size="28"><Reading /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalBooks }}</div>
            <div class="stat-label">馆藏图书</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #67C23A;">
            <el-icon size="28"><User /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">{{ stats.totalReaders }}</div>
            <div class="stat-label">注册读者</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #E6A23C;">
            <el-icon size="28"><Document /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              {{ stats.borrowStats?.totalBorrowed || 0 }}
            </div>
            <div class="stat-label">借出图书</div>
          </div>
        </el-card>
      </el-col>
      <el-col :span="6">
        <el-card shadow="hover" class="stat-card">
          <div class="stat-icon" style="background: #F56C6C;">
            <el-icon size="28"><WarningFilled /></el-icon>
          </div>
          <div class="stat-info">
            <div class="stat-value">
              {{ stats.borrowStats?.totalOverdue || 0 }}
            </div>
            <div class="stat-label">逾期未还</div>
          </div>
        </el-card>
      </el-col>
    </el-row>

    <!-- 最近借阅 -->
    <el-card class="section-card">
      <template #header>
        <span>最近借阅记录</span>
      </template>
      <el-table :data="recentLends" stripe style="width: 100%">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="bookName" label="图书名称" min-width="150" />
        <el-table-column prop="readerName" label="借阅人" width="120" />
        <el-table-column prop="lendDate" label="借书日期" width="110">
          <template #default="{ row }">
            {{ row.lendDate ? row.lendDate.substring(0, 10) : '-' }}
          </template>
        </el-table-column>
        <el-table-column prop="shouldBackDate" label="应还日期" width="110">
          <template #default="{ row }">
            {{ row.shouldBackDate ? row.shouldBackDate.substring(0, 10) : '-' }}
          </template>
        </el-table-column>
        <el-table-column label="状态" width="80">
          <template #default="{ row }">
            <el-tag :type="getStatusTag(row.status).type" size="small">
              {{ getStatusTag(row.status).text }}
            </el-tag>
          </template>
        </el-table-column>
      </el-table>
    </el-card>
  </div>
</template>

<style scoped>
.stat-row {
  margin-bottom: 20px;
}

.stat-card {
  cursor: pointer;
}

.stat-card :deep(.el-card__body) {
  display: flex;
  align-items: center;
  gap: 16px;
  padding: 20px;
}

.stat-icon {
  width: 56px;
  height: 56px;
  display: flex;
  align-items: center;
  justify-content: center;
  border-radius: 8px;
  color: #fff;
  flex-shrink: 0;
}

.stat-value {
  font-size: 24px;
  font-weight: bold;
  color: #303133;
}

.stat-label {
  font-size: 13px;
  color: #909399;
  margin-top: 4px;
}

.section-card {
  margin-bottom: 20px;
}
</style>