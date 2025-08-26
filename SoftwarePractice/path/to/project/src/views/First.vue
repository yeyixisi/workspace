<script setup>
import Header from '@/components/Header.vue';
import LeftSidebar from '@/components/LeftSidebar.vue';
import HomeworkDetail from '@/components/courses/HomeworkDetail.vue';
import { ref, onMounted, onUnmounted } from 'vue';

// 当前作业 ID
const currentHomeworkId = ref(null);

// 监听事件总线
onMounted(() => {
  // 确保 eventBus 存在
  if (!window.eventBus) {
    console.error('Global eventBus is not initialized!');
    return;
  }

  window.eventBus.$on('updateHomeworkDetail', (homeworkId) => {
    currentHomeworkId.value = homeworkId;
  });
});

// 移除事件监听
onUnmounted(() => {
  if (window.eventBus) {
    window.eventBus.$off('updateHomeworkDetail');
  }
});
</script>