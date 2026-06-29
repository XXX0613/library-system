<script setup>
import { ref, onMounted, reactive } from 'vue'
import { bookApi } from '@/api/book'
import { typeApi } from '@/api/type'
import { ElMessage, ElMessageBox } from 'element-plus'

const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const typeList = ref([])

const queryParams = reactive({
  page: 1,
  limit: 10,
  keyword: '',
  typeId: null
})

const dialogVisible = ref(false)
const dialogTitle = ref('')
const formRef = ref(null)
const form = reactive({
  id: null, isbn: '', name: '', author: '', publisher: '',
  publishDate: '', typeId: null, price: null, stock: 0, description: ''
})

const rules = {
  name: [{ required: true, message: '请输入书名', trigger: 'blur' }],
  isbn: [{ required: true, message: '请输入ISBN', trigger: 'blur' }]
}

const loadTypes = async () => {
  try {
    const res = await typeApi.listAll()
    if (res.code === 0) typeList.value = res.data
  } catch (err) { console.error('加载分类失败:', err) }
}

const loadData = async () => {
  loading.value = true
  try {
    let res
    if (queryParams.typeId) {
      res = await bookApi.getByType(queryParams.typeId, { page: queryParams.page, limit: queryParams.limit })
    } else if (queryParams.keyword) {
      res = await bookApi.search(queryParams.keyword, { page: queryParams.page, limit: queryParams.limit })
    } else {
      res = await bookApi.getList({ page: queryParams.page, limit: queryParams.limit })
    }
    if (res.code === 0) {
      tableData.value = res.data
      total.value = res.count || 0
    }
  } catch (err) { console.error('加载图书列表失败:', err) }
  finally { loading.value = false }
}

const handleSearch = () => { queryParams.page = 1; loadData() }
const handlePageChange = (page) => { queryParams.page = page; loadData() }

const resetForm = () => {
  Object.assign(form, {
    id: null, isbn: '', name: '', author: '', publisher: '',
    publishDate: '', typeId: null, price: null, stock: 0, description: ''
  })
}

const handleAdd = () => { resetForm(); dialogTitle.value = '添加图书'; dialogVisible.value = true }
const handleEdit = async (row) => {
  resetForm()
  dialogTitle.value = '编辑图书'
  try {
    const res = await bookApi.getById(row.id)
    if (res.code === 0) Object.assign(form, res.data)
  } catch (err) { console.error('获取图书信息失败:', err) }
  dialogVisible.value = true
}

const handleSubmit = async () => {
  if (!formRef.value) return
  try { await formRef.value.validate() } catch { return }
  try {
    if (form.id) {
      await bookApi.update(form)
      ElMessage.success('更新成功')
    } else {
      await bookApi.add(form)
      ElMessage.success('添加成功')
    }
    dialogVisible.value = false
    loadData()
  } catch (err) { console.error('保存失败:', err) }
}

const handleDelete = async (row) => {
  try {
    await ElMessageBox.confirm(`确定删除《${row.name}》吗？`, '警告', { type: 'warning' })
    await bookApi.delete(row.id)
    ElMessage.success('删除成功')
    loadData()
  } catch (err) { if (err !== 'cancel') console.error('删除失败:', err) }
}

onMounted(() => { loadTypes(); loadData() })
</script>

<template>
  <div class="books-page">
    <el-card class="search-card">
      <el-form :inline="true" :model="queryParams">
        <el-form-item label="分类">
          <el-select v-model="queryParams.typeId" placeholder="全部" clearable @change="handleSearch">
            <el-option v-for="t in typeList" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="搜索">
          <el-input v-model="queryParams.keyword" placeholder="书名/作者/ISBN" clearable @keyup.enter="handleSearch" />
        </el-form-item>
        <el-form-item>
          <el-button type="primary" @click="handleSearch">搜索</el-button>
          <el-button type="success" @click="handleAdd">添加图书</el-button>
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="id" label="ID" width="60" />
        <el-table-column prop="isbn" label="ISBN" width="130" />
        <el-table-column prop="name" label="书名" min-width="160" />
        <el-table-column prop="author" label="作者" width="100" />
        <el-table-column prop="publisher" label="出版社" width="120" />
        <el-table-column label="可借/总数" width="100">
          <template #default="{ row }">
            <span :style="{ color: (row.stock || 0) <= 0 ? '#F56C6C' : '#67C23A' }">
              {{ row.stock || 0 }}
            </span>
            <span style="color:#909399"> / {{ (row.stock || 0) + (row.borrowCount || 0) }}</span>
          </template>
        </el-table-column>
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

    <el-dialog v-model="dialogVisible" :title="dialogTitle" width="560px" destroy-on-close>
      <el-form ref="formRef" :model="form" :rules="rules" label-width="80px">
        <el-form-item label="ISBN" prop="isbn">
          <el-input v-model="form.isbn" />
        </el-form-item>
        <el-form-item label="书名" prop="name">
          <el-input v-model="form.name" />
        </el-form-item>
        <el-form-item label="作者">
          <el-input v-model="form.author" />
        </el-form-item>
        <el-form-item label="出版社">
          <el-input v-model="form.publisher" />
        </el-form-item>
        <el-form-item label="分类">
          <el-select v-model="form.typeId" placeholder="请选择分类">
            <el-option v-for="t in typeList" :key="t.id" :label="t.name" :value="t.id" />
          </el-select>
        </el-form-item>
        <el-form-item label="价格">
          <el-input-number v-model="form.price" :min="0" :precision="2" />
        </el-form-item>
        <el-form-item label="库存总数">
          <el-input-number v-model="form.totalStock" :min="0" placeholder="总数量" />
        </el-form-item>
        <el-form-item label="可借数量">
          <el-input-number v-model="form.stock" :min="0" placeholder="当前可借" />
        </el-form-item>
        <el-form-item label="出版日期">
          <el-date-picker v-model="form.publishDate" type="date" placeholder="选择日期" value-format="YYYY-MM-DD" />
        </el-form-item>
        <el-form-item label="简介">
          <el-input v-model="form.description" type="textarea" :rows="3" />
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