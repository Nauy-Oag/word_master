<template>
  <div class="max-w-7xl mx-auto px-4 py-8">
    <!-- 欢迎区域 -->
    <div class="mb-8 animate-fade-in">
      <h1 class="text-3xl font-bold text-white mb-2">
        你好，{{ userStore.userInfo?.username }} 👋
      </h1>
      <p class="text-gray-400">今天也要坚持学习哦！</p>
    </div>
    
    <!-- 统计卡片 -->
    <div class="grid grid-cols-2 lg:grid-cols-4 gap-4 mb-8">
      <div 
        v-for="(stat, index) in statCards" 
        :key="stat.key"
        class="gradient-card rounded-2xl p-6 animate-slide-up"
        :class="`delay-${(index + 1) * 100}`"
      >
        <div class="flex items-start justify-between">
          <div>
            <p class="text-gray-400 text-sm mb-1">{{ stat.label }}</p>
            <p class="text-3xl font-bold text-white">{{ stats[stat.key] || 0 }}</p>
          </div>
          <div 
            class="w-12 h-12 rounded-xl flex items-center justify-center"
            :class="stat.bgClass"
          >
            <el-icon class="text-2xl" :class="stat.iconClass">
              <component :is="stat.icon" />
            </el-icon>
          </div>
        </div>
        <p class="text-gray-500 text-xs mt-3">{{ stat.desc }}</p>
      </div>
    </div>
    
    <!-- 快速操作 -->
    <div class="grid grid-cols-1 md:grid-cols-2 gap-6 mb-8">
      <!-- 开始学习卡片 -->
      <div class="gradient-card rounded-2xl p-6 animate-slide-up delay-200">
        <h3 class="text-lg font-semibold text-white mb-4">快速开始</h3>
        <div class="flex flex-col sm:flex-row gap-4">
          <router-link 
            to="/study" 
            class="flex-1 bg-gradient-to-r from-sky-500 to-sky-600 hover:from-sky-400 hover:to-sky-500 text-white rounded-xl p-4 flex items-center justify-center space-x-3 transition-all btn-hover"
          >
            <el-icon class="text-2xl"><EditPen /></el-icon>
            <span class="font-medium">开始背单词</span>
          </router-link>
          <router-link 
            to="/words" 
            class="flex-1 bg-white/10 hover:bg-white/20 text-white rounded-xl p-4 flex items-center justify-center space-x-3 transition-all"
          >
            <el-icon class="text-2xl"><Document /></el-icon>
            <span class="font-medium">浏览词库</span>
          </router-link>
        </div>
      </div>
      
      <!-- 学习提醒 -->
      <div class="gradient-card rounded-2xl p-6 animate-slide-up delay-300">
        <h3 class="text-lg font-semibold text-white mb-4">学习提醒</h3>
        <div class="space-y-3">
          <div 
            v-if="stats.pendingReview > 0"
            class="flex items-center space-x-3 p-3 bg-amber-500/10 rounded-lg"
          >
            <div class="w-10 h-10 bg-amber-500/20 rounded-lg flex items-center justify-center">
              <el-icon class="text-amber-400"><Bell /></el-icon>
            </div>
            <div>
              <p class="text-white font-medium">有 {{ stats.pendingReview }} 个单词待复习</p>
              <p class="text-gray-400 text-sm">及时复习可以加深记忆</p>
            </div>
          </div>
          <div 
            v-else
            class="flex items-center space-x-3 p-3 bg-green-500/10 rounded-lg"
          >
            <div class="w-10 h-10 bg-green-500/20 rounded-lg flex items-center justify-center">
              <el-icon class="text-green-400"><Check /></el-icon>
            </div>
            <div>
              <p class="text-white font-medium">暂无待复习单词</p>
              <p class="text-gray-400 text-sm">继续学习新单词吧</p>
            </div>
          </div>
        </div>
      </div>
    </div>
    
    <!-- 图表区域 -->
    <div class="gradient-card rounded-2xl p-6 animate-slide-up delay-400">
      <h3 class="text-lg font-semibold text-white mb-6">学习概览</h3>
      <div class="h-64">
        <v-chart :option="chartOption" autoresize />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useUserStore } from '@/store/user'
import { getStudyStats } from '@/api/study'
import { use } from 'echarts/core'
import { CanvasRenderer } from 'echarts/renderers'
import { PieChart } from 'echarts/charts'
import { TitleComponent, TooltipComponent, LegendComponent } from 'echarts/components'
import VChart from 'vue-echarts'
import { 
  EditPen, Document, Bell, Check,
  TrendCharts, Timer, Trophy, Collection
} from '@element-plus/icons-vue'

use([CanvasRenderer, PieChart, TitleComponent, TooltipComponent, LegendComponent])

const userStore = useUserStore()
const stats = ref({
  todayLearned: 0,
  pendingReview: 0,
  mastered: 0,
  total: 0
})

const statCards = [
  {
    key: 'todayLearned',
    label: '今日已学',
    desc: '今天学习的单词数',
    icon: TrendCharts,
    bgClass: 'bg-sky-500/20',
    iconClass: 'text-sky-400'
  },
  {
    key: 'pendingReview',
    label: '待复习',
    desc: '需要复习的单词',
    icon: Timer,
    bgClass: 'bg-amber-500/20',
    iconClass: 'text-amber-400'
  },
  {
    key: 'mastered',
    label: '已掌握',
    desc: '熟练掌握的单词',
    icon: Trophy,
    bgClass: 'bg-green-500/20',
    iconClass: 'text-green-400'
  },
  {
    key: 'total',
    label: '总学习',
    desc: '累计学习单词数',
    icon: Collection,
    bgClass: 'bg-indigo-500/20',
    iconClass: 'text-indigo-400'
  }
]

const chartOption = computed(() => ({
  tooltip: {
    trigger: 'item',
    backgroundColor: 'rgba(15, 23, 42, 0.9)',
    borderColor: 'rgba(255, 255, 255, 0.1)',
    textStyle: {
      color: '#fff'
    }
  },
  legend: {
    orient: 'vertical',
    right: '5%',
    top: 'center',
    textStyle: {
      color: '#94a3b8'
    }
  },
  series: [
    {
      name: '学习状态',
      type: 'pie',
      radius: ['40%', '70%'],
      center: ['35%', '50%'],
      avoidLabelOverlap: false,
      itemStyle: {
        borderRadius: 10,
        borderColor: '#0f172a',
        borderWidth: 2
      },
      label: {
        show: false
      },
      emphasis: {
        label: {
          show: true,
          fontSize: 16,
          fontWeight: 'bold',
          color: '#fff'
        }
      },
      labelLine: {
        show: false
      },
      data: [
        { 
          value: stats.value.mastered, 
          name: '已掌握',
          itemStyle: { color: '#10b981' }
        },
        { 
          value: stats.value.pendingReview, 
          name: '待复习',
          itemStyle: { color: '#f59e0b' }
        },
        { 
          value: Math.max(0, stats.value.total - stats.value.mastered - stats.value.pendingReview), 
          name: '学习中',
          itemStyle: { color: '#0ea5e9' }
        }
      ]
    }
  ]
}))

async function fetchStats() {
  try {
    const res = await getStudyStats()
    stats.value = res.data
  } catch (error) {
    console.error('Failed to fetch stats:', error)
  }
}

onMounted(() => {
  fetchStats()
})
</script>

