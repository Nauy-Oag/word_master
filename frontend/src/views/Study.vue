<template>
  <div class="max-w-4xl mx-auto px-4 py-8">
    <!-- 加载状态 -->
    <div v-if="loading" class="flex flex-col items-center justify-center h-96">
      <div class="w-16 h-16 border-4 border-sky-500 border-t-transparent rounded-full animate-spin"></div>
      <p class="mt-4 text-gray-400">正在加载单词...</p>
    </div>
    
    <!-- 没有单词可学 -->
    <div v-else-if="words.length === 0 && !loading" class="flex flex-col items-center justify-center h-96">
      <div class="w-24 h-24 bg-gradient-to-br from-green-400 to-green-600 rounded-full flex items-center justify-center mb-6">
        <el-icon class="text-5xl text-white"><Check /></el-icon>
      </div>
      <h2 class="text-2xl font-bold text-white mb-2">太棒了！</h2>
      <p class="text-gray-400 text-center">
        暂时没有需要学习的单词<br/>
        休息一下，稍后再来复习吧
      </p>
      <el-button type="primary" class="mt-6" @click="fetchWords">
        重新加载
      </el-button>
    </div>
    
    <!-- 学习界面 -->
    <template v-else>
      <!-- 进度条 -->
      <div class="mb-8">
        <div class="flex items-center justify-between mb-2">
          <span class="text-gray-400">学习进度</span>
          <span class="text-white font-medium">{{ currentIndex + 1 }} / {{ words.length }}</span>
        </div>
        <div class="h-2 bg-white/10 rounded-full overflow-hidden">
          <div 
            class="h-full progress-gradient rounded-full transition-all duration-300"
            :style="{ width: `${((currentIndex + 1) / words.length) * 100}%` }"
          ></div>
        </div>
      </div>
      
      <!-- 单词卡片 -->
      <div 
        class="flip-card h-80 sm:h-96 cursor-pointer"
        :class="{ 'flipped': isFlipped }"
        @click="toggleFlip"
      >
        <div class="flip-card-inner">
          <!-- 正面 - 单词 -->
          <div class="flip-card-front glass rounded-2xl p-8 flex flex-col items-center justify-center">
            <div class="text-center">
              <!-- 新词标记 -->
              <span 
                v-if="currentWord.isNew" 
                class="inline-block px-3 py-1 bg-sky-500/20 text-sky-400 text-sm rounded-full mb-4"
              >
                新词
              </span>
              <span 
                v-else 
                class="inline-block px-3 py-1 bg-amber-500/20 text-amber-400 text-sm rounded-full mb-4"
              >
                复习
              </span>
              
              <!-- 单词 -->
              <h1 class="text-4xl sm:text-5xl font-bold text-white mb-4 font-mono">
                {{ currentWord.word }}
              </h1>
              
              <!-- 音标 -->
              <p v-if="currentWord.phonetic" class="text-xl text-gray-400 mb-6">
                {{ currentWord.phonetic }}
              </p>
              
              <!-- 难度 -->
              <div class="flex items-center justify-center space-x-1">
                <span 
                  v-for="i in 5" 
                  :key="i"
                  class="w-2 h-2 rounded-full"
                  :class="i <= currentWord.difficultyLevel ? 'bg-sky-400' : 'bg-white/20'"
                ></span>
              </div>
              
              <!-- 提示 -->
              <p class="text-gray-500 text-sm mt-6">点击卡片查看释义</p>
            </div>
          </div>
          
          <!-- 背面 - 释义 -->
          <div class="flip-card-back glass rounded-2xl p-8 flex flex-col">
            <div class="flex-1 overflow-y-auto">
              <!-- 单词和音标 -->
              <div class="text-center mb-6">
                <h2 class="text-2xl font-bold text-white font-mono">{{ currentWord.word }}</h2>
                <p v-if="currentWord.phonetic" class="text-gray-400">{{ currentWord.phonetic }}</p>
              </div>
              
              <!-- 释义 -->
              <div class="mb-6">
                <h3 class="text-sky-400 text-sm font-medium mb-2">释义</h3>
                <p class="text-white text-lg leading-relaxed">{{ currentWord.definition }}</p>
              </div>
              
              <!-- 例句 -->
              <div v-if="currentWord.exampleSentence">
                <h3 class="text-sky-400 text-sm font-medium mb-2">例句</h3>
                <p class="text-gray-300 italic leading-relaxed">{{ currentWord.exampleSentence }}</p>
              </div>
            </div>
          </div>
        </div>
      </div>
      
      <!-- 操作按钮 -->
      <div class="flex items-center justify-center space-x-4 mt-8">
        <button
          class="flex-1 max-w-32 h-14 bg-red-500/20 hover:bg-red-500/30 text-red-400 rounded-xl font-medium transition-all flex items-center justify-center space-x-2"
          :disabled="submitting"
          @click="handleFeedback(0)"
        >
          <el-icon><Close /></el-icon>
          <span>不认识</span>
        </button>
        
        <button
          class="flex-1 max-w-32 h-14 bg-amber-500/20 hover:bg-amber-500/30 text-amber-400 rounded-xl font-medium transition-all flex items-center justify-center space-x-2"
          :disabled="submitting"
          @click="handleFeedback(1)"
        >
          <el-icon><QuestionFilled /></el-icon>
          <span>模糊</span>
        </button>
        
        <button
          class="flex-1 max-w-32 h-14 bg-green-500/20 hover:bg-green-500/30 text-green-400 rounded-xl font-medium transition-all flex items-center justify-center space-x-2"
          :disabled="submitting"
          @click="handleFeedback(2)"
        >
          <el-icon><Check /></el-icon>
          <span>认识</span>
        </button>
      </div>
      
      <!-- 快捷键提示 -->
      <div class="hidden sm:flex items-center justify-center space-x-6 mt-6 text-gray-500 text-sm">
        <span><kbd class="px-2 py-1 bg-white/10 rounded">空格</kbd> 翻转卡片</span>
        <span><kbd class="px-2 py-1 bg-white/10 rounded">1</kbd> 不认识</span>
        <span><kbd class="px-2 py-1 bg-white/10 rounded">2</kbd> 模糊</span>
        <span><kbd class="px-2 py-1 bg-white/10 rounded">3</kbd> 认识</span>
      </div>
    </template>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted } from 'vue'
import { getStudyWords } from '@/api/word'
import { submitFeedback } from '@/api/study'
import { Check, Close, QuestionFilled } from '@element-plus/icons-vue'
import { ElMessage } from 'element-plus'

const words = ref([])
const currentIndex = ref(0)
const isFlipped = ref(false)
const loading = ref(true)
const submitting = ref(false)

const currentWord = computed(() => words.value[currentIndex.value] || {})

// 获取待学习单词
async function fetchWords() {
  loading.value = true
  try {
    const res = await getStudyWords(20)
    words.value = res.data || []
    currentIndex.value = 0
    isFlipped.value = false
  } catch (error) {
    console.error('Failed to fetch words:', error)
  } finally {
    loading.value = false
  }
}

// 翻转卡片
function toggleFlip() {
  isFlipped.value = !isFlipped.value
}

// 提交反馈
async function handleFeedback(feedback) {
  if (submitting.value || !currentWord.value.id) return
  
  submitting.value = true
  try {
    await submitFeedback({
      wordId: currentWord.value.id,
      feedback
    })
    
    // 显示反馈提示
    const messages = ['继续加油！', '再想想~', '很棒！']
    ElMessage({
      message: messages[feedback],
      type: feedback === 2 ? 'success' : feedback === 1 ? 'warning' : 'info',
      duration: 1000
    })
    
    // 下一个单词
    if (currentIndex.value < words.value.length - 1) {
      currentIndex.value++
      isFlipped.value = false
    } else {
      // 学习完毕，重新加载
      ElMessage.success('本轮学习完成！')
      await fetchWords()
    }
  } finally {
    submitting.value = false
  }
}

// 键盘快捷键
function handleKeydown(e) {
  if (e.key === ' ' || e.key === 'Enter') {
    e.preventDefault()
    toggleFlip()
  } else if (e.key === '1') {
    handleFeedback(0)
  } else if (e.key === '2') {
    handleFeedback(1)
  } else if (e.key === '3') {
    handleFeedback(2)
  }
}

onMounted(() => {
  fetchWords()
  window.addEventListener('keydown', handleKeydown)
})

onUnmounted(() => {
  window.removeEventListener('keydown', handleKeydown)
})
</script>

