import { defineStore } from 'pinia'
import { ref, computed } from 'vue'
import { login as loginApi, register as registerApi, getCurrentUser } from '@/api/auth'
import { ElMessage } from 'element-plus'

export const useUserStore = defineStore('user', () => {
  const token = ref('')
  const userInfo = ref(null)
  
  const isLoggedIn = computed(() => !!token.value)
  
  // 从本地存储初始化
  function initFromStorage() {
    const storedToken = localStorage.getItem('token')
    const storedUser = localStorage.getItem('userInfo')
    
    if (storedToken) {
      token.value = storedToken
    }
    
    if (storedUser) {
      try {
        userInfo.value = JSON.parse(storedUser)
      } catch (e) {
        console.error('Failed to parse user info:', e)
      }
    }
  }
  
  // 登录
  async function login(formData) {
    try {
      const res = await loginApi(formData)
      const data = res.data
      
      token.value = data.token
      userInfo.value = {
        userId: data.userId,
        username: data.username,
        email: data.email,
        avatar: data.avatar
      }
      
      // 持久化存储
      localStorage.setItem('token', data.token)
      localStorage.setItem('userInfo', JSON.stringify(userInfo.value))
      
      ElMessage.success('登录成功')
      return true
    } catch (error) {
      return false
    }
  }
  
  // 注册
  async function register(formData) {
    try {
      await registerApi(formData)
      ElMessage.success('注册成功，请登录')
      return true
    } catch (error) {
      return false
    }
  }
  
  // 登出
  function logout() {
    token.value = ''
    userInfo.value = null
    localStorage.removeItem('token')
    localStorage.removeItem('userInfo')
  }
  
  // 刷新用户信息
  async function refreshUserInfo() {
    try {
      const res = await getCurrentUser()
      userInfo.value = res.data
      localStorage.setItem('userInfo', JSON.stringify(res.data))
    } catch (error) {
      console.error('Failed to refresh user info:', error)
    }
  }
  
  return {
    token,
    userInfo,
    isLoggedIn,
    initFromStorage,
    login,
    register,
    logout,
    refreshUserInfo
  }
})

