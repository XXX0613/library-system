import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { authApi } from '@/api/auth'

export const useAuthStore = defineStore('auth', () => {
  // 状态
  const user = ref(JSON.parse(localStorage.getItem('userInfo') || 'null'))
  const accessToken = ref(localStorage.getItem('accessToken') || '')
  const refreshToken = ref(localStorage.getItem('refreshToken') || '')

  // 计算属性
  const isLoggedIn = computed(() => !!accessToken.value)
  const isAdmin = computed(() => user.value?.userType === 'admin')
  const isReader = computed(() => user.value?.userType === 'reader')
  const username = computed(() => user.value?.username || '')
  const userId = computed(() => user.value?.userId || null)

  // 登录
  async function login(credentials) {
    const res = await authApi.login(credentials)
    const data = res.data

    accessToken.value = data.accessToken
    refreshToken.value = data.refreshToken
    user.value = {
      userId: data.userId,
      username: data.username,
      userType: data.userType
    }

    // 持久化到 localStorage
    localStorage.setItem('accessToken', data.accessToken)
    localStorage.setItem('refreshToken', data.refreshToken)
    localStorage.setItem('userInfo', JSON.stringify(user.value))

    return data
  }

  // 登出
  function logout() {
    accessToken.value = ''
    refreshToken.value = ''
    user.value = null
    localStorage.removeItem('accessToken')
    localStorage.removeItem('refreshToken')
    localStorage.removeItem('userInfo')
  }

  // 刷新 Token
  async function refreshAccessToken() {
    try {
      const res = await authApi.refreshToken(refreshToken.value)
      accessToken.value = res.data.accessToken
      localStorage.setItem('accessToken', res.data.accessToken)
      return true
    } catch {
      logout()
      return false
    }
  }

  return {
    user,
    accessToken,
    refreshToken,
    isLoggedIn,
    isAdmin,
    isReader,
    username,
    userId,
    login,
    logout,
    refreshAccessToken
  }
})
