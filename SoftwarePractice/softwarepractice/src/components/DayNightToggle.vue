<template>
  <el-switch
    v-model="isDark"
    active-text="🌙"
    inactive-text="☀️"
    @change="toggleTheme"
  />
</template>

<script setup>
import { ref, watch } from 'vue'
import { defineEmits } from 'vue'

const emit = defineEmits()
const isDark = ref(false)

const toggleTheme = () => {
  const theme = isDark.value ? 'dark' : 'light'
  emit('themeChange', theme)
}
</script>

<style scoped>
/* 可选：设置 switch 外观间距 */
.el-switch {
  margin-left: 20px;
}
</style>
