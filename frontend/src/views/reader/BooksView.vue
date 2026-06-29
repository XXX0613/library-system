<script setup>
import { ref, onMounted, reactive } from 'vue'
import { bookApi } from '@/api/book'
import { typeApi } from '@/api/type'
import { lendApi } from '@/api/lend'
import { useAuthStore } from '@/stores/auth'
import { ElMessage, ElMessageBox } from 'element-plus'

const authStore = useAuthStore()
const loading = ref(false)
const tableData = ref([])
const total = ref(0)
const typeList = ref([])

const queryParams = reactive({ page: 1, limit: 10, keyword: '', typeId: null })

const detailVisible = ref(false)
const detailBook = ref(null)

const borrowVisible = ref(false)
const borrowForm = reactive({ bookId: null, bookName: '', borrowDays: 7 })
const borrowLoading = ref(false)

const loadTypes = async () => {
  try { const res = await typeApi.listAll(); if (res.code === 0) typeList.value = res.data }
  catch (err) { console.error('加载分类失败:', err) }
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
    if (res.code === 0) { tableData.value = res.data; total.value = res.count || 0 }
  } catch (err) { console.error('加载图书失败:', err) }
  finally { loading.value = false }
}

const handleSearch = () => { queryParams.page = 1; loadData() }
const handlePageChange = (page) => { queryParams.page = page; loadData() }
const handleDetail = (row) => { detailBook.value = row; detailVisible.value = true }

const handleBorrow = (row) => {
  borrowForm.bookId = row.id
  borrowForm.bookName = row.name
  borrowForm.borrowDays = 7
  borrowVisible.value = true
}

const handleConfirmBorrow = async () => {
  borrowLoading.value = true
  try {
    await lendApi.borrow({
      readerId: authStore.userId,
      bookId: borrowForm.bookId,
      count: 1,
      borrowDays: borrowForm.borrowDays
    })
    ElMessage.success(`借阅《${borrowForm.bookName}》成功！请在我的借阅中查看`)
    borrowVisible.value = false
    loadData()
  } catch (err) {
    // 超时情况下操作可能已完成，仍然关闭对话框并刷新
    if (err.message && err.message.includes('timeout')) {
      ElMessage.warning('请求超时，借阅可能已完成，请到"我的借阅"中确认')
      borrowVisible.value = false
      loadData()
    } else {
      console.error('借阅失败:', err)
    }
  } finally {
    borrowLoading.value = false
  }
}

onMounted(() => { loadTypes(); loadData() })
</script>

<template>
  <div class="reader-books">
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
        </el-form-item>
      </el-form>
    </el-card>

    <el-card>
      <el-table :data="tableData" stripe v-loading="loading">
        <el-table-column prop="name" label="书名" min-width="180" />
        <el-table-column prop="author" label="作者" width="120" />
        <el-table-column prop="publisher" label="出版社" width="140" />
        <el-table-column prop="isbn" label="ISBN" width="130" />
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
            <el-button type="primary" size="small" @click="handleDetail(row)">详情</el-button>
            <el-button type="success" size="small" :disabled="!row.stock || row.stock <= 0" @click="handleBorrow(row)">
              {{ row.stock && row.stock > 0 ? '借阅' : '无库存' }}
            </el-button>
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

    <!-- 图书详情对话框 -->
    <el-dialog v-model="detailVisible" title="图书详情" width="480px">
      <template v-if="detailBook">
        <p><strong>书名：</strong>{{ detailBook.name }}</p>
        <p><strong>作者：</strong>{{ detailBook.author }}</p>
        <p><strong>出版社：</strong>{{ detailBook.publisher }}</p>
        <p><strong>ISBN：</strong>{{ detailBook.isbn }}</p>
        <p><strong>价格：</strong>¥{{ detailBook.price }}</p>
        <p><strong>库存：</strong>{{ detailBook.stock }}</p>
        <p><strong>简介：</strong>{{ detailBook.description || '暂无' }}</p>
      </template>
    </el-dialog>

    <!-- 借阅确认对话框 -->
    <el-dialog v-model="borrowVisible" title="确认借阅" width="420px">
      <el-form :model="borrowForm" label-width="80px">
        <el-form-item label="图书">
          <span>{{ borrowForm.bookName }}</span>
        </el-form-item>
        <el-form-item label="借阅天数">
          <el-input-number v-model="borrowForm.borrowDays" :min="1" :max="30" />
          <span style="margin-left:8px;color:#909399;font-size:12px;">默认7天，最长30天</span>
        </el-form-item>
      </el-form>
      <template #footer>
        <el-button @click="borrowVisible = false">取消</el-button>
        <el-button type="primary" :loading="borrowLoading" @click="handleConfirmBorrow">
          确认借阅
        </el-button>
      </template>
    </el-dialog>
  </div>
</template>

<style scoped>
.search-card { margin-bottom: 16px; }
.pagination-wrapper { display: flex; justify-content: flex-end; margin-top: 16px; }
</style>