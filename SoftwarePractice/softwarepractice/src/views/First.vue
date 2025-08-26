<script setup>
import { ref } from 'vue';
import Header from '@/components/first/Header.vue';
import DayNightToggle from "@/components/DayNightToggle.vue";
import { onMounted, watch } from 'vue';
import { wsClient } from '@/Utils/webSocketUtil';
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user'

const router = useRouter();
const currentTheme = ref('light');
const userStore = useUserStore();

// 处理主题变化
const handleThemeChange = (theme) => {
  currentTheme.value = theme;
  document.getElementById('app').className = theme;
};

onMounted(() => {
  userStore.initialize();
  const path = router.currentRoute.value.path;
  if (path === '/First' || path === '/' || path === '') {
    router.replace('/First/home');
  }
});
</script>

<template>
  <div class="first-container" :class="currentTheme">
    <!-- 顶部Header -->
    <header class="first-header">
      <Header @themeChange="handleThemeChange" />
    </header>

    <!-- 主内容区域 -->
    <main class="first-main">
      <div class="content-wrapper">
        <RouterView />
      </div>
    </main>
  </div>
</template>

<style scoped>
.first-container {
  min-height: 100vh;
  display: flex;
  flex-direction: column;
  overflow: hidden;
  background-color: #f3e3c3;
  transition: background-color 0.3s ease;
}

.first-header {
  position: sticky;
  top: 0;
  z-index: 100;
  height: 64px;
  background-color: #a87d43;
  box-shadow: 0 2px 10px rgba(0, 0, 0, 0.1);
  border-bottom: 1px solid #5a3921;
}

.first-main {
  flex: 1;
  padding: 0px;
  width: 100%;
  overflow-y: auto; 
  position: relative; 
  margin: 0 auto;
}
</style>