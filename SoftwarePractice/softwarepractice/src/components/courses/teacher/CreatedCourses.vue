<template>
  <div class="pixel-courses">
    <h1 class="pixel-title">已创建课程</h1>

    <!-- 创建新课程按钮 -->
    <button class="pixel-button pixel-primary" @click="goToCreateCourse">
      <span class="button-text">创建新课程</span>
      <span class="button-shadow"></span>
    </button>

    <!-- 搜索区域 -->
    <div class="pixel-search-area">
      <div class="pixel-input-container">
        <input 
          v-model="searchQuery" 
          class="pixel-input" 
          placeholder="搜索课程名称"
        >
        <span class="input-shadow"></span>
      </div>
      <button class="pixel-button pixel-search" @click="onSearch">
        <span class="button-text">查询</span>
        <span class="button-shadow"></span>
      </button>
    </div>

    <!-- 课程卡片列表 -->
    <div class="pixel-course-list">
      <CourseCard
        v-for="course in filteredCourses"
        :key="course.courseName"
        :course="course"
        :class="{'pixel-ended-course': course.status === '已结束'}"
      />
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import CourseCard from './CourseCard.vue'
import { fetchMyCourses } from '@/stores/course'

const userStore = useUserStore()
const router = useRouter()
const searchQuery = ref('')
const courses = ref([])

onMounted(() => {
  const teacherName = userStore.userInfo.name
  fetchMyCourses(teacherName).then(data => {
    courses.value = data
  })
})

const filteredCourses = computed(() => {
  return courses.value.filter(course =>
    course.courseName.includes(searchQuery.value)
  )
})

const goToCreateCourse = () => {
  router.push('/First/create-course')
}

const onSearch = () => {
  console.log('搜索条件:', searchQuery.value)
}
</script>

<style scoped>
.pixel-courses {
  padding: 20px;
  background-color: #e4f0d0; /* 星露谷风格浅绿色背景 */
  color: #5a3921; /* 深棕色文字 */
  min-height: 100vh;
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.pixel-title {
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  margin-bottom: 30px;
  font-size: 24px;
}

.pixel-search-area {
  display: flex;
  justify-content: flex-start;
  align-items: center;
  margin-bottom: 30px;
  gap: 10px;
}

.pixel-input-container {
  position: relative;
}

.pixel-input {
  position: relative;
  width: 300px;
  height: 40px;
  padding: 8px 12px;
  border: 3px solid #5a3921;
  background-color: #f5f5f5;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  z-index: 2;
}

.input-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: 1;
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
  margin-bottom: 20px;
}

.pixel-search {
  background-color: #8fbc8f;
  height: 40px;
}

.pixel-button:hover {
  background-color: #9ccc65;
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

.pixel-course-list {
  display: grid;
  grid-template-columns: repeat(auto-fit, minmax(300px, 1fr));
  gap: 20px;
  padding: 10px;
}


.pixel-ended-course {
  opacity: 0.7;
  filter: grayscale(30%);
}


</style>