<template>
  <div class="min-h-screen gradient-bg flex items-center justify-center p-4">
    <!-- 背景装饰 -->
    <div class="absolute inset-0 overflow-hidden pointer-events-none">
      <div class="absolute -top-40 -left-40 w-80 h-80 bg-indigo-500/20 rounded-full blur-3xl"></div>
      <div class="absolute -bottom-40 -right-40 w-80 h-80 bg-sky-500/20 rounded-full blur-3xl"></div>
    </div>
    
    <!-- 注册卡片 -->
    <div class="relative w-full max-w-md animate-slide-up">
      <div class="glass rounded-2xl p-8 shadow-2xl">
        <!-- Logo 和标题 -->
        <div class="text-center mb-8">
          <div class="inline-flex items-center justify-center w-16 h-16 bg-gradient-to-br from-indigo-400 to-indigo-600 rounded-2xl mb-4 shadow-lg shadow-indigo-500/30">
            <el-icon class="text-3xl text-white"><UserFilled /></el-icon>
          </div>
          <h1 class="text-2xl font-bold text-white mb-2">创建账号</h1>
          <p class="text-gray-400">开始你的单词学习之旅</p>
        </div>
        
        <!-- 注册表单 -->
        <el-form ref="formRef" :model="form" :rules="rules" class="space-y-5">
          <el-form-item prop="username">
            <div class="dark-input w-full">
              <el-input
                v-model="form.username"
                placeholder="用户名 (3-20个字符)"
                size="large"
                :prefix-icon="User"
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="email">
            <div class="dark-input w-full">
              <el-input
                v-model="form.email"
                placeholder="邮箱"
                size="large"
                :prefix-icon="Message"
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="password">
            <div class="dark-input w-full">
              <el-input
                v-model="form.password"
                type="password"
                placeholder="密码 (至少6个字符)"
                size="large"
                :prefix-icon="Lock"
                show-password
              />
            </div>
          </el-form-item>
          
          <el-form-item prop="confirmPassword">
            <div class="dark-input w-full">
              <el-input
                v-model="form.confirmPassword"
                type="password"
                placeholder="确认密码"
                size="large"
                :prefix-icon="Lock"
                show-password
                @keyup.enter="handleRegister"
              />
            </div>
          </el-form-item>
          
          <el-button
            type="primary"
            size="large"
            class="w-full h-12 text-base font-medium btn-hover"
            :loading="loading"
            @click="handleRegister"
          >
            注 册
          </el-button>
        </el-form>
        
        <!-- 登录链接 -->
        <div class="mt-6 text-center">
          <span class="text-gray-400">已有账号？</span>
          <router-link to="/login" class="text-sky-400 hover:text-sky-300 ml-1 font-medium">
            立即登录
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
import { User, Lock, Message, UserFilled } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const formRef = ref(null)
const loading = ref(false)

const form = reactive({
  username: '',
  email: '',
  password: '',
  confirmPassword: ''
})

const validateConfirmPassword = (rule, value, callback) => {
  if (value !== form.password) {
    callback(new Error('两次输入的密码不一致'))
  } else {
    callback()
  }
}

const rules = {
  username: [
    { required: true, message: '请输入用户名', trigger: 'blur' },
    { min: 3, max: 20, message: '用户名长度需在3-20个字符之间', trigger: 'blur' }
  ],
  email: [
    { required: true, message: '请输入邮箱', trigger: 'blur' },
    { type: 'email', message: '请输入正确的邮箱格式', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 6, message: '密码长度至少6个字符', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请确认密码', trigger: 'blur' },
    { validator: validateConfirmPassword, trigger: 'blur' }
  ]
}

async function handleRegister() {
  if (!formRef.value) return
  
  await formRef.value.validate(async (valid) => {
    if (!valid) return
    
    loading.value = true
    try {
      const success = await userStore.register({
        username: form.username,
        email: form.email,
        password: form.password
      })
      if (success) {
        router.push('/login')
      }
    } finally {
      loading.value = false
    }
  })
}
</script>

