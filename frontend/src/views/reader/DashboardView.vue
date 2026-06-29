<script setup>
import { ref, onMounted } from 'vue'
import { readerApi } from '@/api/reader'
import { useAuthStore } from '@/stores/auth'

const authStore = useAuthStore()
const loading = ref(false)
const readerInfo = ref(null)

const loadData = async () => {
  loading.value = true
  try {
    const res = await readerApi.getCurrentUser()
    if (res.code === 0) readerInfo.value = res.data
  } catch (err) { console.error('加载信息失败:', err) }
  finally { loading.value = false }
}

onMounted(loadData)
</script>

<template>
  <div class="reader-dashboard" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="16">
        <el-card class="welcome-card">
          <h2>欢迎回来，{{ readerInfo?.realName || authStore.username }}</h2>
          <p>学号：{{ readerInfo?.readerNumber || '-' }} | 院系：{{ readerInfo?.department || '-' }}</p>
        </el-card>

        <el-row :gutter="20" class="stat-row">
          <el-col :span="8">
            <el-card shadow="hover" class="mini-stat">
              <div class="stat-num" style="color:#409EFF">{{ readerInfo?.borrowCount || 0 }}</div>
              <div class="stat-txt">当前借阅</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="mini-stat">
              <div class="stat-num" style="color:#F56C6C">¥{{ (readerInfo?.fineAmount || 0).toFixed(2) }}</div>
              <div class="stat-txt">待缴罚款</div>
            </el-card>
          </el-col>
          <el-col :span="8">
            <el-card shadow="hover" class="mini-stat">
              <div class="stat-num" style="color:#67C23A">{{ readerInfo?.status === 0 ? '正常' : '禁用' }}</div>
              <div class="stat-txt">账户状态</div>
            </el-card>
          </el-col>
        </el-row>
      </el-col>

      <el-col :span="8">
        <el-card class="profile-card">
          <template #header><span>个人信息</span></template>
          <div class="info-item"><span>邮箱：</span>{{ readerInfo?.email || '-' }}</div>
          <div class="info-item"><span>电话：</span>{{ readerInfo?.tel || '-' }}</div>
          <div class="info-item"><span>地址：</span>{{ readerInfo?.address || '-' }}</div>
          <div class="info-item"><span>注册日期：</span>{{ readerInfo?.registerDate?.substring(0, 10) || '-' }}</div>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>

<style scoped>
.welcome-card { margin-bottom: 20px; }
.welcome-card h2 { margin: 0 0 8px 0; color: #303133; }
.welcome-card p { margin: 0; color: #909399; }

.stat-row { margin-bottom: 20px; }
.mini-stat { text-align: center; }
.mini-stat .stat-num { font-size: 26px; font-weight: bold; }
.mini-stat .stat-txt { font-size: 12px; color: #909399; margin-top: 4px; }

.profile-card .info-item { padding: 6px 0; font-size: 13px; color: #606266; }
.profile-card .info-item span { color: #909399; }
</style>