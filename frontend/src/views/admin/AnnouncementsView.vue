<script setup>
import { ref, onMounted, reactive } from 'vue'
import { noticeApi } from '@/api/notice'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, limit: 10 })

const dialogVisible = ref(false)
const sendDialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({ id: null, title: '', content: '' })
const sendForm = reactive({ title: '', content: '' })

const rules = {
  title: [{ required: true, message: '请输入标题', trigger: 'blur' }],
  content: [{ required: true, message: '请输入内容', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await noticeApi.getList(queryParams)
    if (res.code === 0) {
      tableData.value = res.data
      total.value = res.count || 0
    }
  } catch (err) { console.error('加载公告失败:', err) }
  finally { loading.value = false }
}

const handlePageChange = (page) => { queryParams.page = page; loadData() }

const handleAdd = () => {
  Object.assign(form, { id: null, title: '', content: '' })
  dialogTitle.value = '添加公告'; dialogVisible.value = true
}

const handleEdit = async (row) => {
  try {
    const res = await noticeApi.getById(row.id)
    if (res.code === 0) {
      Object.assign(form, { id: res.data.id, title: res.data.title, content: res.data.content })
    }
  } catch (err) { console.error('获取公告失败:', err) }
  dialogTitle.value = '编辑公告'; dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  try {
    if (form.id) {
      await noticeApi.update({ id: form.id, title: form.title, content: form.content })
      ElMessage.success('更新成功')
    } else {
      await noticeApi.add({ title: form.title, content: form.content })
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (err) { console.error('保存失败:', err) }
}

const handlePublish = async (row) => {
  try { await noticeApi.publish(row.id); ElMessage.success('已发布'); loadData() }
  catch (err) { console.error('发布失败:', err) }
}

const handleUnpublish = async (row) => {
  try { await noticeApi.unpublish(row.id); ElMessage.success('已下线'); loadData() }
  catch (err) { console.error('下线失败:', err) }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm('确定删除该公告吗？', '警告', { type: 'warning' })
    await noticeApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

const handleSend = async () => {
  if (!sendForm.title || !sendForm.content) {
    ElMessage.warning('标题和内容不能为空'); return
  }
  try {
    const res = await noticeApi.send(sendForm)
    if (res.code === 0) {
      ElMessage.success(`公告已发布，已推送给 ${res.data.sentCount} 位读者`)
      sendDialogVisible.value = false
      sendForm.title = ''; sendForm.content = ''
      loadData()
    }
  } catch (err) { console.error('发送失败:', err) }
}

onMounted(loadData)
</script>

<template>
  <div class="announcements-page">
    <el-card class="search-card">
      <el-button type="success" @click="handleAdd">添加公告</el-button>
      <el-button type="warning" @click="sendDialogVisible = true">发送公告推送</el-button>
    </el-card>

    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="title" label="标题" min-width="200" />
        <el-table-column label="状态" width="100">
          <template #default="{ row }">
            <el-tag :type="row.status === 1 ? 'success' : 'info'" size="small">
              {{ row.status === 1 ? '已发布' : '草稿' }}
            </el-tag>
          </template>
        </el-table-column>
        <el-table-column label="创建时间" width="160">
          <template #default="{ row }">{{ row.createTime?.substring(0, 16) || '-' }}</template>
        </el-table-column>
        <el-table-column label="操作" width="280" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
            <el-button v-if="row.status !== 1" type="success" size="small" @click="handlePublish(row)">发布</el-button>
            <el-button v-else type="warning" size="small" @click="handleUnpublish(row)">下线</el-button>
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

    <!-- 添加/编辑对话框 -->
    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="60px">
        <el-form-item label="标题" prop="title">
          <el-input v-model="form.title" />
        </el-form-item>
        <el-form-item label="内容" prop="content">
          <el-input v-model="form.content" type="textarea" :rows="6" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>

    <!-- 发送推送对话框 -->
    <el-dialog v-model="sendDialogVisible" title="发送公告推送" width="560px" destroy-on-close>
      <el-form :model="sendForm" label-width="60px">
        <el-form-item label="标题">
          <el-input v-model="sendForm.title" placeholder="公告标题" />
        </el-form-item>
        <el-form-item label="内容">
          <el-input v-model="sendForm.content" type="textarea" :rows="6" placeholder="公告内容" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="sendDialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSend">发布并推送</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>