<script setup>
import { ref, onMounted, reactive } from 'vue'
import { adminApi } from '@/api/admin'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const queryParams = reactive({ page: 1, limit: 10, username: '', jobNumber: '' })

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: null, username: '', password: '', jobNumber: '', realName: '', sex: 1, tel: ''
})

const rules = {
  username: [{ required: true, message: '请输入用户名', trigger: 'blur' }],
  password: [{ required: true, message: '请输入密码', trigger: 'blur' }]
}

const loadData = async () => {
  loading.value = true
  try {
    const res = await adminApi.getList(queryParams)
    if (res.code === 0 && res.data) {
      tableData.value = res.data.data || []
      total.value = res.data.total || 0
    }
  } catch (err) { console.error('加载管理员列表失败:', err) }
  finally { loading.value = false }
}

const handleSearch = () => { queryParams.page = 1; loadData() }
const handlePageChange = (page) => { queryParams.page = page; loadData() }

const resetForm = () => {
  Object.assign(form, { id: null, username: '', password: '', jobNumber: '', realName: '', sex: 1, tel: '' })
}

const handleAdd = () => { resetForm(); dialogTitle.value = '添加管理员'; dialogVisible.value = true }
const handleEdit = async (row) => {
  resetForm()
  dialogTitle.value = '编辑管理员'
  try {
    const res = await adminApi.getCurrentUser()
    console.log('获取管理员详情:', row, res)
    Object.assign(form, { ...row, password: '' })
  } catch (err) { console.error('获取管理员信息失败:', err) }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  try {
    if (form.id) {
      ElMessage.info('编辑管理员功能需单独开发')
    } else {
      await adminApi.add(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (err) { console.error('保存失败:', err) }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除管理员 "${row.username}" 吗？`, '警告', { type: 'warning' })
    await adminApi.delete(row.id.toString())
    ElMessage.success('删除成功')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

onMounted(loadData)
</script>

<template>
  <div class="admins-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="用户名">
          <el-input v-model="queryParams.username" placeholder="用户名" clearable />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="queryParams.jobNumber" placeholder="工号" clearable />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button type="success" @click="handleAdd">添加管理员</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="username" label="用户名" width="120" />
        <el-table-column prop="realName" label="姓名" width="100" />
        <el-table-column prop="jobNumber" label="工号" width="120" />
        <el-table-column prop="tel" label="电话" width="130" />
        <el-table-column prop="createTime" label="创建时间" min-width="160" />
        <el-table-column label="操作" width="160" fixed="right">
          <template #default="{ row }">
            <el-button type="primary" size="small" @click="handleEdit(row)">编辑</el-button>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="480px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="用户名" prop="username">
          <el-input v-model="form.username" :disabled="!!form.id" />
        </el-form-item>
        <el-form-item v-if="!form.id" label="密码" prop="password">
          <el-input v-model="form.password" type="password" show-password />
        </el-form-item>
        <el-form-item label="姓名">
          <el-input v-model="form.realName" />
        </el-form-item>
        <el-form-item label="工号">
          <el-input v-model="form.jobNumber" />
        </el-form-item>
        <el-form-item label="性别">
          <el-radio-group v-model="form.sex">
            <el-radio :value="1">男</el-radio>
            <el-radio :value="2">女</el-radio>
          </el-radio-group>
        </el-form-item>
        <el-form-item label="电话">
          <el-input v-model="form.tel" />
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="dialogVisible = false">取消</el-button>
        <el-button type="primary" @click="handleSubmit">确定</el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>