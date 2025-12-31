<template>
  <router-view />
</template>

<script setup>
import { onMounted } from 'vue'
import { useUserStore } from '@/store/user'

const userStore = useUserStore()

onMounted(() => {
  // 尝试从本地存储恢复用户状态
  userStore.initFromStorage()
})
</script>

