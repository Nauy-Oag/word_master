<template>
  <div class="min-h-screen gradient-bg flex items-center justify-center p-4">
    <!-- 背景装饰 -->
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
      <div class="absolute -top-40 -right-40 w-80 h-80 bg-sky-500/20 rounded-full blur-3xl"></div>
      <div class="absolute -bottom-40 -left-40 w-80 h-80 bg-indigo-500/20 rounded-full blur-3xl"></div>
    </div>
    
    <!-- 登录卡片 -->
    <div class="relative w-full max-w-md animate-slide-up">
      <div class="glass rounded-2xl p-8 shadow-2xl">
        <!-- Logo 和标题 -->
        <div class="text-center mb-8">
          <div class="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-sky-400 to-sky-600 rounded-2xl mb-4 shadow-lg shadow-sky-500/30">
            <el-icon class="text-3xl text-white"><Reading /></el-icon>
          </div>
          <h1 class="text-2xl font-bold text-white mb-2">Word Master</h1>
          <p class="text-gray-400">智能背单词系统</p>
        </div>
        
        <!-- 登录表单 -->
        <el-form ref="formRef" :model="form" :rules="rules" class="space-y-5">
          <el-form-item prop="username">
            <div class="dark-input w-full">
              <el-input
                v-model="form.username"
                placeholder="用户名"
                size="large"
                :prefix-icon="User"
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="password">
            <div class="dark-input w-full">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码"
                size="large"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleLogin"
              />
            </div>
          </el-form-item>
          
          <el-button
            type="primary"
            size="large"
            class="w-full h-12 text-base font-medium btn-hover"
            :loading="loading"
            @click="handleLogin"
          >
            登 录
          </el-button>
        </el-form>
        
        <!-- 注册链接 -->
        <div class="mt-6 text-center">
          <span class="text-gray-400">还没有账号？</span>
          <router-link to="/register" class="text-sky-400 hover:text-sky-300 ml-1 font-medium">
            立即注册
          </router-link>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, reactive } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { User, Lock, Reading } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  password: ''
})

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' }
  ]
}

async function handleLogin() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const success = await userStore.login(form)
      if (success) {
        router.push('/')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

