<template>
  <div class="max-w-7xl mx-auto px-4 py-8">
    <!-- 标题和搜索 -->
    <div class="flex flex-col sm:flex-row sm:items-center sm:justify-between gap-4 mb-8">
      <h1 class="text-2xl font-bold text-white">词库浏览</h1>
      
      <div class="flex flex-col sm:flex-row gap-3">
        <!-- 搜索框 -->
        <div class="dark-input">
          <el-input
            v-model="searchKeyword"
            placeholder="搜索单词..."
            :prefix-icon="Search"
            clearable
            @input="handleSearch"
          />
        </div>
        
        <!-- 分类筛选 -->
        <el-select
          v-model="selectedCategory"
          placeholder="选择分类"
          clearable
          class="w-40"
          @change="handleFilter"
        >
          <el-option
            v-for="cat in categories"
            :key="cat"
            :label="cat"
            :value="cat"
          />
        </el-select>
        
        <!-- 难度筛选 -->
        <el-select
          v-model="selectedDifficulty"
          placeholder="难度"
          clearable
          class="w-32"
          @change="handleFilter"
        >
          <el-option
            v-for="i in 5"
            :key="i"
            :label="`难度 ${i}`"
            :value="i"
          />
        </el-select>
      </div>
    </div>
    
    <!-- 单词列表 -->
    <div class="gradient-card rounded-2xl overflow-hidden">
      <!-- 加载状态 -->
      <div v-if="loading" class="flex items-center justify-center py-20">
        <div class="w-10 h-10 border-4 border-sky-500 border-t-transparent rounded-full animate-spin"></div>
      </div>
      
      <!-- 空状态 -->
      <div v-else-if="words.length === 0" class="text-center py-20">
        <el-icon class="text-5xl text-gray-500 mb-4"><Document /></el-icon>
        <p class="text-gray-400">暂无单词数据</p>
      </div>
      
      <!-- 单词表格 -->
      <template v-else>
        <div class="overflow-x-auto">
          <table class="w-full">
            <thead class="bg-white/5">
              <tr class="text-left text-gray-400 text-sm">
                <th class="px-6 py-4 font-medium">单词</th>
                <th class="px-6 py-4 font-medium hidden sm:table-cell">音标</th>
                <th class="px-6 py-4 font-medium">释义</th>
                <th class="px-6 py-4 font-medium hidden md:table-cell">分类</th>
                <th class="px-6 py-4 font-medium hidden lg:table-cell">难度</th>
              </tr>
            </thead>
            <tbody class="divide-y divide-white/5">
              <tr 
                v-for="word in words" 
                :key="word.id"
                class="hover:bg-white/5 transition-colors cursor-pointer"
                @click="showWordDetail(word)"
              >
                <td class="px-6 py-4">
                  <span class="text-white font-mono font-medium">{{ word.word }}</span>
                </td>
                <td class="px-6 py-4 hidden sm:table-cell">
                  <span class="text-gray-400 text-sm">{{ word.phonetic }}</span>
                </td>
                <td class="px-6 py-4">
                  <span class="text-gray-300 line-clamp-1">{{ word.definition }}</span>
                </td>
                <td class="px-6 py-4 hidden md:table-cell">
                  <span class="px-2 py-1 bg-sky-500/20 text-sky-400 text-xs rounded">
                    {{ word.category }}
                  </span>
                </td>
                <td class="px-6 py-4 hidden lg:table-cell">
                  <div class="flex items-center space-x-1">
                    <span 
                      v-for="i in 5" 
                      :key="i"
                      class="w-2 h-2 rounded-full"
                      :class="i <= word.difficultyLevel ? 'bg-sky-400' : 'bg-white/20'"
                    ></span>
                  </div>
                </td>
              </tr>
            </tbody>
          </table>
        </div>
        
        <!-- 分页 -->
        <div class="flex items-center justify-center py-6 border-t border-white/5">
          <el-pagination
            v-model:current-page="currentPage"
            v-model:page-size="pageSize"
            :total="total"
            :page-sizes="[10, 20, 50]"
            layout="sizes, prev, pager, next"
            background
            @size-change="handleSizeChange"
            @current-change="handlePageChange"
          />
        </div>
      </template>
    </div>
    
    <!-- 单词详情弹窗 -->
    <el-dialog
      v-model="dialogVisible"
      :title="selectedWord?.word"
      width="500px"
      class="word-dialog"
    >
      <div v-if="selectedWord" class="space-y-4">
        <div>
          <h3 class="text-gray-500 text-sm mb-1">音标</h3>
          <p class="text-lg">{{ selectedWord.phonetic || '-' }}</p>
        </div>
        <div>
          <h3 class="text-gray-500 text-sm mb-1">释义</h3>
          <p class="text-lg">{{ selectedWord.definition }}</p>
        </div>
        <div v-if="selectedWord.exampleSentence">
          <h3 class="text-gray-500 text-sm mb-1">例句</h3>
          <p class="text-gray-600 italic">{{ selectedWord.exampleSentence }}</p>
        </div>
        <div class="flex items-center justify-between pt-4 border-t">
          <span class="px-3 py-1 bg-sky-100 text-sky-600 text-sm rounded">
            {{ selectedWord.category }}
          </span>
          <div class="flex items-center space-x-1">
            <span class="text-gray-500 text-sm mr-2">难度:</span>
            <span 
              v-for="i in 5" 
              :key="i"
              class="w-3 h-3 rounded-full"
              :class="i <= selectedWord.difficultyLevel ? 'bg-sky-400' : 'bg-gray-200'"
            ></span>
          </div>
        </div>
      </div>
    </el-dialog>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { getWordList, getCategories } from '@/api/word'
import { Search, Document } from '@element-plus/icons-vue'

const words = ref([])
const categories = ref([])
const loading = ref(true)
const currentPage = ref(1)
const pageSize = ref(20)
const total = ref(0)
const searchKeyword = ref('')
const selectedCategory = ref('')
const selectedDifficulty = ref(null)
const dialogVisible = ref(false)
const selectedWord = ref(null)

let searchTimer = null

async function fetchWords() {
  loading.value = true
  try {
    const res = await getWordList({
      page: currentPage.value,
      size: pageSize.value,
      keyword: searchKeyword.value,
      category: selectedCategory.value,
      difficulty: selectedDifficulty.value
    })
    words.value = res.data.records || []
    total.value = res.data.total || 0
  } catch (error) {
    console.error('Failed to fetch words:', error)
  } finally {
    loading.value = false
  }
}

async function fetchCategories() {
  try {
    const res = await getCategories()
    categories.value = res.data || []
  } catch (error) {
    console.error('Failed to fetch categories:', error)
  }
}

function handleSearch() {
  clearTimeout(searchTimer)
  searchTimer = setTimeout(() => {
    currentPage.value = 1
    fetchWords()
  }, 300)
}

function handleFilter() {
  currentPage.value = 1
  fetchWords()
}

function handlePageChange() {
  fetchWords()
}

function handleSizeChange() {
  currentPage.value = 1
  fetchWords()
}

function showWordDetail(word) {
  selectedWord.value = word
  dialogVisible.value = true
}

onMounted(() => {
  fetchWords()
  fetchCategories()
})
</script>

<style>
.word-dialog .el-dialog__header {
  font-weight: bold;
  font-size: 1.25rem;
}
</style>

