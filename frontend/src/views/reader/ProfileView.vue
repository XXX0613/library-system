<script setup>
import { ref, onMounted, reactive } from 'vue'
import { readerApi } from '@/api/reader'
import { useAuthStore } from '@/stores/auth'
import { ElMessage } from 'element-plus'

const authStore = useAuthStore()
const loading = ref(false)
const formRef = ref(null)

const form = reactive({
  id: null, realName: '', sex: 1, department: '', tel: '', email: '', address: '', birthday: '', avatar: ''
})

const pwdForm = reactive({ id: null, oldPassword: '', newPassword: '', confirmPassword: '' })

const loadData = async () => {
  loading.value = true
  try {
    const res = await readerApi.getCurrentUser()
    if (res.code === 0) {
      const d = res.data
      Object.assign(form, d)
      pwdForm.id = d.id
    }
  } catch (err) { console.error('加载个人信息失败:', err) }
  finally { loading.value = false }
}

const handleUpdateProfile = async () => {
  try {
    await readerApi.update(form)
    ElMessage.success('个人信息更新成功')
  } catch (err) { console.error('更新失败:', err) }
}

const handleUpdatePassword = async () => {
  if (pwdForm.newPassword !== pwdForm.confirmPassword) {
    ElMessage.warning('两次密码不一致'); return
  }
  try {
    await readerApi.updatePassword(pwdForm.id, pwdForm.oldPassword, pwdForm.newPassword)
    ElMessage.success('密码修改成功')
    pwdForm.oldPassword = ''; pwdForm.newPassword = ''; pwdForm.confirmPassword = ''
  } catch (err) { console.error('密码修改失败:', err) }
}

const handleAvatarUpload = async (file) => {
  try {
    const res = await readerApi.uploadAvatar(file.raw || file)
    if (res.code === 0) {
      form.avatar = res.data
      await readerApi.update({ id: form.id, avatar: res.data })
      ElMessage.success('头像上传成功')
    }
  } catch (err) { console.error('头像上传失败:', err) }
}

onMounted(loadData)
</script>

<template>
  <div class="reader-profile" v-loading="loading">
    <el-row :gutter="20">
      <el-col :span="12">
        <el-card>
          <template #header><span>个人信息</span></template>
          <el-form ref="formRef" :model="form" label-width="80px">
            <el-form-item label="学号">
              <el-input :model-value="form.readerNumber" disabled />
            </el-form-item>
            <el-form-item label="姓名">
              <el-input v-model="form.realName" />
            </el-form-item>
            <el-form-item label="性别">
              <el-radio-group v-model="form.sex">
                <el-radio :value="1">男</el-radio>
                <el-radio :value="2">女</el-radio>
              </el-radio-group>
            </el-form-item>
            <el-form-item label="院系">
              <el-input v-model="form.department" />
            </el-form-item>
            <el-form-item label="电话">
              <el-input v-model="form.tel" />
            </el-form-item>
            <el-form-item label="邮箱">
              <el-input v-model="form.email" />
            </el-form-item>
            <el-form-item label="地址">
              <el-input v-model="form.address" />
            </el-form-item>
            <el-form-item label="头像">
              <el-upload
                :show-file-list="false"
                :before-upload="(f) => { handleAvatarUpload(f); return false }"
              >
                <el-button type="primary" size="small">上传头像</el-button>
              </el-upload>
            </el-form-item>
            <el-form-item>
              <el-button type="primary" @click="handleUpdateProfile">保存修改</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>

      <el-col :span="12">
        <el-card>
          <template #header><span>修改密码</span></template>
          <el-form :model="pwdForm" label-width="80px">
            <el-form-item label="原密码">
              <el-input v-model="pwdForm.oldPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="新密码">
              <el-input v-model="pwdForm.newPassword" type="password" show-password />
            </el-form-item>
            <el-form-item label="确认密码">
              <el-input v-model="pwdForm.confirmPassword" type="password" show-password />
            </el-form-item>
            <el-form-item>
              <el-button type="warning" @click="handleUpdatePassword">修改密码</el-button>
            </el-form-item>
          </el-form>
        </el-card>
      </el-col>
    </el-row>
  </div>
</template>