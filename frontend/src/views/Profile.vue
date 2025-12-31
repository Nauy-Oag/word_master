<template>
  <div class="max-w-2xl mx-auto px-4 py-8">
    <h1 class="text-2xl font-bold text-white mb-8">个人中心</h1>
    
    <!-- 用户信息卡片 -->
    <div class="gradient-card rounded-2xl p-6 mb-6">
      <div class="flex items-center space-x-6">
        <el-avatar 
          :size="80" 
          class="bg-gradient-to-br from-sky-400 to-indigo-500 text-3xl font-bold"
        >
          {{ userStore.userInfo?.username?.charAt(0).toUpperCase() }}
        </el-avatar>
        <div>
          <h2 class="text-xl font-bold text-white mb-1">
            {{ userStore.userInfo?.username }}
          </h2>
          <p class="text-gray-400">{{ userStore.userInfo?.email }}</p>
        </div>
      </div>
    </div>
    
    <!-- 学习统计 -->
    <div class="gradient-card rounded-2xl p-6 mb-6">
      <h3 class="text-lg font-semibold text-white mb-4">学习统计</h3>
      <div class="grid grid-cols-2 gap-4">
        <div class="bg-white/5 rounded-xl p-4 text-center">
          <p class="text-3xl font-bold text-sky-400">{{ stats.total }}</p>
          <p class="text-gray-400 text-sm mt-1">累计学习</p>
        </div>
        <div class="bg-white/5 rounded-xl p-4 text-center">
          <p class="text-3xl font-bold text-green-400">{{ stats.mastered }}</p>
          <p class="text-gray-400 text-sm mt-1">已掌握</p>
        </div>
        <div class="bg-white/5 rounded-xl p-4 text-center">
          <p class="text-3xl font-bold text-amber-400">{{ stats.pendingReview }}</p>
          <p class="text-gray-400 text-sm mt-1">待复习</p>
        </div>
        <div class="bg-white/5 rounded-xl p-4 text-center">
          <p class="text-3xl font-bold text-indigo-400">{{ stats.todayLearned }}</p>
          <p class="text-gray-400 text-sm mt-1">今日已学</p>
        </div>
      </div>
    </div>
    
    <!-- 操作 -->
    <div class="gradient-card rounded-2xl p-6">
      <h3 class="text-lg font-semibold text-white mb-4">账号操作</h3>
      <div class="space-y-3">
        <button 
          class="w-full flex items-center justify-between p-4 bg-white/5 hover:bg-white/10 rounded-xl transition-colors"
          @click="handleLogout"
        >
          <div class="flex items-center space-x-3">
            <el-icon class="text-xl text-red-400"><SwitchButton /></el-icon>
            <span class="text-white">退出登录</span>
          </div>
          <el-icon class="text-gray-400"><ArrowRight /></el-icon>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { getStudyStats } from '@/api/study'
import { SwitchButton, ArrowRight } from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const stats = ref({
  todayLearned: 0,
  pendingReview: 0,
  mastered: 0,
  total: 0
})

async function fetchStats() {
  try {
    const res = await getStudyStats()
    stats.value = res.data
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

function handleLogout() {
  userStore.logout()
  router.push('/login')
}

onMounted(() => {
  fetchStats()
})
</script>

