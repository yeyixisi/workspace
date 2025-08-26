<template>
  <div class="pixel-course-card">
    <div class="pixel-card-content">
      <div class="pixel-course-info">
        <h3 class="pixel-course-title">{{ course.courseName }}</h3>
        <p class="pixel-course-teacher">授课教师：{{ course.teacher }}</p>
        <p class="pixel-course-time">上课时间：{{ course.time }}</p>
        <div class="pixel-course-footer">
          <span class="pixel-course-status" :class="'pixel-' + getStatusClass(course.status)">
            {{ course.status }}
          </span>
          <div class="pixel-actions">
            <button class="pixel-button pixel-primary" @click="handleViewDetails">
              <span class="button-text">查看详情</span>
              <span class="button-shadow"></span>
            </button>
            <button 
              v-if="showCancel"
              class="pixel-button pixel-danger" 
              @click="$emit('cancel', course)"
            >
              <span class="button-text">取消选课</span>
              <span class="button-shadow"></span>
            </button>
          </div>
        </div>
      </div>
    </div>
    <div class="pixel-card-shadow"></div>
  </div>
</template>

<script setup>
import { defineProps } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();
const props = defineProps({
  course: {
    type: Object,
    required: true,
  },
  showCancel: {
    type: Boolean,
    default: false,
  },
});

const getStatusClass = (status) => {
  switch (status) {
    case '进行中':
      return 'status-active';
    case '未开始':
      return 'status-inactive';
    case '已完成':
      return 'status-completed';
    default:
      return '';
  }
};

const handleViewDetails = () => {
  router.push({
    path: '/First/st-course-detail',
    query: { course: JSON.stringify(props.course) }
  });
};
</script>

<style scoped>
.pixel-course-card {
  position: relative;
  width: 340px;
  margin: 16px;
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.pixel-card-content {
  position: relative;
  background-color: #f5f5f5;
  border: 4px solid #5a3921;
  padding: 16px;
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

.pixel-course-info {
  padding: 8px;
}

.pixel-course-title {
  font-size: 14px;
  font-weight: bold;
  margin: 8px 0;
  color: #5a3921;
  text-shadow: 2px 2px 0 #8fbc8f;
}

.pixel-course-teacher {
  font-size: 10px;
  color: #5a3921;
  margin-bottom: 8px;
}

.pixel-course-time {
  font-size: 10px;
  color: #5a3921;
  margin-bottom: 12px;
}

.pixel-course-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.pixel-course-status {
  font-size: 10px;
  padding: 4px 8px;
  border-radius: 0;
  color: white;
  border: 2px solid #5a3921;
  box-shadow: 2px 2px 0 rgba(0, 0, 0, 0.2);
}

.pixel-status-active {
  background-color: #7da666;
}

.pixel-status-inactive {
  background-color: #8fbc8f;
}

.pixel-status-completed {
  background-color: #409eff;
}

.pixel-actions {
  display: flex;
  gap: 8px;
}

.pixel-button {
  position: relative;
  padding: 6px 12px;
  border: none;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 10px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
}

.pixel-primary {
  background-color: #7da666;
  color: white;
}

.pixel-danger {
  background-color: #e47a7a;
  color: white;
}

.pixel-button:hover {
  filter: brightness(1.1);
}

.pixel-button:active {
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

.button-text {
  position: relative;
  z-index: 1;
}


</style>