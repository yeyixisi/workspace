<template>
  <div class="stardew-course-card">
    <h4 class="course-title">{{ course.courseName }}</h4>
    <p class="course-teacher">授课教师：{{ course.teacherNickname }}</p>
    <p class="course-schedule">上课时间：{{ course.time }}</p>
    <div class="stardew-course-actions">
      <button 
        class="stardew-button stardew-small-btn stardew-primary-btn"
        @click="handleViewDetails"
      >
        <span class="button-shadow"></span>
        查看详情
      </button>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router';
import { useUserStore } from '@/stores/user'

const router = useRouter();
const userStore = useUserStore()

const props =defineProps({
  course: Object,
  activeTab: String
});



const handleViewDetails = () => {
  const courseId = props.course.courseId
  // 根据用户角色跳转到不同的课程详情页面
  if (userStore.userInfo.role === 'teacher') {
    router.push({
      path: '/First/course-detail',
      query: { courseId }
    })
  } else if (userStore.userInfo.role === 'student') {
    router.push({
      path: '/First/st-course-detail',
      query: { courseId }
    })
  } else {
    alert('未知身份，无法跳转')
  }
};
</script>

<style scoped>
.stardew-course-card {
  padding: 15px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
}

.course-title {
  padding: 10px;
  font-size: 20px;
  margin-bottom: 8px;
}

.course-teacher, .course-schedule {
  font-size: 15px;
  margin-bottom: 5px;
  color: #8b5a2b;
}

.stardew-course-actions {
  margin-top: 10px;
  display: flex;
  justify-content: flex-end;
  gap: 8px;
}

.course-grade {
  font-size: 20px;
  color: #d87c7c;
}

.stardew-button {
  position: relative;
  padding: 8px 15px;
  background-color: #7da666;
  color: white;
  border: 3px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.1s ease;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

.stardew-button:hover {
  background-color: #8fbc8f;
}

.stardew-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(90, 57, 33, 0.2);
}

.stardew-small-btn {
  padding: 5px 10px;
  font-size: 10px;
}

.stardew-primary-btn {
  background-color: #7da666;
}

.stardew-primary-btn:hover {
  background-color: #8fbc8f;
}

.stardew-danger-btn {
  background-color: #d87c7c;
}

.stardew-danger-btn:hover {
  background-color: #e68a8a;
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
</style>
