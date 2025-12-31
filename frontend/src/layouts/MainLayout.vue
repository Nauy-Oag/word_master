<template>
  <div class="min-h-screen gradient-bg">
    <!-- 顶部导航 -->
    <nav class="glass border-b border-white/10 sticky top-0 z-50">
      <div class="max-w-7xl mx-auto px-4 sm:px-6 lg:px-8">
        <div class="flex items-center justify-between h-16">
          <!-- Logo -->
          <div class="flex items-center space-x-3">
            <div class="w-10 h-10 bg-gradient-to-br from-sky-400 to-sky-600 rounded-xl flex items-center justify-center shadow-lg shadow-sky-500/30">
              <el-icon class="text-xl text-white"><Reading /></el-icon>
            </div>
            <span class="text-xl font-bold text-white">Word Master</span>
          </div>
          
          <!-- 桌面端导航 -->
          <div class="hidden md:flex items-center space-x-1">
            <router-link
              v-for="item in navItems"
              :key="item.path"
              :to="item.path"
              class="flex items-center space-x-2 px-4 py-2 rounded-lg text-gray-300 hover:text-white hover:bg-white/10 transition-all"
              :class="{ 'bg-white/10 text-white': $route.path === item.path }"
            >
              <el-icon><component :is="item.icon" /></el-icon>
              <span>{{ item.name }}</span>
            </router-link>
          </div>
          
          <!-- 用户信息 -->
          <div class="flex items-center space-x-4">
            <el-dropdown trigger="click" @command="handleCommand">
              <div class="flex items-center space-x-2 cursor-pointer text-gray-300 hover:text-white">
                <el-avatar :size="36" class="bg-gradient-to-br from-sky-400 to-indigo-500">
                  {{ userStore.userInfo?.username?.charAt(0).toUpperCase() }}
                </el-avatar>
                <span class="hidden sm:block">{{ userStore.userInfo?.username }}</span>
                <el-icon><ArrowDown /></el-icon>
              </div>
              <template #dropdown>
                <el-dropdown-menu>
                  <el-dropdown-item command="profile">
                    <el-icon><User /></el-icon>
                    <span class="ml-2">个人中心</span>
                  </el-dropdown-item>
                  <el-dropdown-item divided command="logout">
                    <el-icon><SwitchButton /></el-icon>
                    <span class="ml-2">退出登录</span>
                  </el-dropdown-item>
                </el-dropdown-menu>
              </template>
            </el-dropdown>
          </div>
        </div>
      </div>
    </nav>
    
    <!-- 移动端底部导航 -->
    <div class="md:hidden fixed bottom-0 left-0 right-0 glass border-t border-white/10 z-50">
      <div class="flex justify-around py-2">
        <router-link
          v-for="item in navItems"
          :key="item.path"
          :to="item.path"
          class="flex flex-col items-center py-2 px-4 text-gray-400"
          :class="{ 'text-sky-400': $route.path === item.path }"
        >
          <el-icon class="text-xl"><component :is="item.icon" /></el-icon>
          <span class="text-xs mt-1">{{ item.name }}</span>
        </router-link>
      </div>
    </div>
    
    <!-- 主内容区 -->
    <main class="pb-20 md:pb-8">
      <router-view v-slot="{ Component }">
        <transition name="fade" mode="out-in">
          <component :is="Component" />
        </transition>
      </router-view>
    </main>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
import { useUserStore } from '@/store/user'
import { 
  Reading, HomeFilled, Document, User, 
  ArrowDown, SwitchButton, EditPen 
} from '@element-plus/icons-vue'

const router = useRouter()
const userStore = useUserStore()

const navItems = [
  { name: '首页', path: '/', icon: HomeFilled },
  { name: '背单词', path: '/study', icon: EditPen },
  { name: '词库', path: '/words', icon: Document }
]

function handleCommand(command) {
  if (command === 'logout') {
    userStore.logout()
    router.push('/login')
  } else if (command === 'profile') {
    router.push('/profile')
  }
}
</script>

<style scoped>
.fade-enter-active,
.fade-leave-active {
  transition: opacity 0.2s ease;
}

.fade-enter-from,
.fade-leave-to {
  opacity: 0;
}
</style>

