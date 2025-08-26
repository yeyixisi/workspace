<template>
  <div class="pixel-work-detail">
    <!-- 返回按钮 -->
    <button class="pixel-back-button" @click="goBack">
      <span class="button-icon">←</span>
      <span class="button-text">返回上一级</span>
      <span class="button-shadow"></span>
    </button>

    <!-- 页面标题 -->
    <h1 class="pixel-page-title">作业详情</h1>

    <div class="pixel-work-card" v-if="work">
      <div class="pixel-card-header">
        <span class="pixel-work-title">{{ work.title }}</span>
        <span class="pixel-tag" :class="'pixel-' + getStatusType(work.status)">
          {{ work.status }}
        </span>
      </div>

      <div class="pixel-card-content">
        <div class="pixel-work-info">
          <div class="pixel-info-row">
            <span class="pixel-info-label">课程名称：</span>
            <span class="pixel-info-value">{{ work.courseName }}</span>
          </div>
          <div class="pixel-info-row">
            <span class="pixel-info-label">截止时间：</span>
            <span class="pixel-info-value">{{ work.deadline }}</span>
          </div>
          <div class="pixel-info-row">
            <span class="pixel-info-label">状态：</span>
            <span class="pixel-info-value">{{ work.status }}</span>
          </div>
        </div>

        <div class="pixel-work-description">
          <h3 class="pixel-subtitle">作业描述</h3>
          <p>{{ work.description }}</p>
        </div>

        <div class="pixel-work-actions">
          <button class="pixel-button pixel-primary" @click="submitWork">
            <span class="button-text">提交作业</span>
            <span class="button-shadow"></span>
          </button>
        </div>
      </div>
      <div class="pixel-card-shadow"></div>
    </div>

    <div v-else class="pixel-empty">
      <div class="pixel-empty-content">
        <span class="pixel-empty-text">未找到作业信息</span>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRoute, useRouter } from 'vue-router';
import { ref, onMounted } from 'vue';

const route = useRoute();
const router = useRouter();
const work = ref(null);

const getStatusType = (status) => {
  return status === '已完成' ? 'success' : 'warning';
};

const goBack = () => {
  router.back();
};

const submitWork = () => {
  work.value.status = '已完成';
};

onMounted(() => {
  const title = decodeURIComponent(route.params.id);
  const { courseName, deadline, status, description } = route.query;

  if (title && courseName && deadline && status) {
    work.value = {
      title,
      courseName,
      deadline,
      status,
      description: description || '暂无描述'
    };
  }
});
</script>

<style scoped>
.pixel-work-detail {
  padding: 20px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  max-width: 800px;
  margin: 0 auto;
}

.pixel-back-button {
  position: relative;
  padding: 6px 12px;
  border: none;
  background-color: #8fbc8f;
  color: white;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
  margin-bottom: 20px;
}

.pixel-back-button:hover {
  background-color: #9ccc65;
}

.pixel-back-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
}

.button-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: -1;
}

.pixel-page-title {
  text-align: center;
  margin-bottom: 30px;
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  font-size: 24px;
}

.pixel-work-card {
  position: relative;
  margin-bottom: 30px;
}

.pixel-card-content {
  position: relative;
  background-color: #f5f5f5;
  border: 4px solid #5a3921;
  padding: 20px;
  z-index: 2;
}

.pixel-card-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: 1;
}

.pixel-card-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  margin-bottom: 20px;
  padding-bottom: 10px;
  border-bottom: 3px solid #5a3921;
}

.pixel-work-title {
  font-weight: bold;
  font-size: 16px;
  color: #5a3921;
}

.pixel-tag {
  font-size: 10px;
  padding: 4px 8px;
  border-radius: 0;
  color: white;
  border: 2px solid #5a3921;
  box-shadow: 2px 2px 0 rgba(0, 0, 0, 0.2);
}

.pixel-success {
  background-color: #7da666;
}

.pixel-warning {
  background-color: #e6a23c;
}

.pixel-info-row {
  margin-bottom: 15px;
  display: flex;
  flex-wrap: wrap;
}

.pixel-info-label {
  font-weight: bold;
  color: #5a3921;
  min-width: 100px;
  font-size: 12px;
}

.pixel-info-value {
  flex: 1;
  color: #5a3921;
  font-size: 12px;
}

.pixel-subtitle {
  color: #5a3921;
  border-bottom: 3px solid #5a3921;
  padding-bottom: 5px;
  margin: 20px 0 15px 0;
  font-size: 14px;
}

.pixel-work-description p {
  color: #5a3921;
  font-size: 12px;
  line-height: 1.5;
}

.pixel-work-actions {
  display: flex;
  justify-content: flex-end;
  margin-top: 20px;
}

.pixel-button {
  position: relative;
  padding: 8px 16px;
  border: none;
  background-color: #8fbc8f;
  color: white;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
}

.pixel-primary {
  background-color: #7da666;
}

.pixel-button:hover {
  filter: brightness(1.1);
}

.pixel-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
}

.pixel-empty {
  padding: 40px 0;
  text-align: center;
}

.pixel-empty-content {
  background-color: #f5f5f5;
  border: 4px solid #5a3921;
  padding: 40px;
  position: relative;
}

.pixel-empty-content::after {
  content: "";
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: -1;
}

.pixel-empty-text {
  color: #5a3921;
  font-size: 14px;
}


</style>