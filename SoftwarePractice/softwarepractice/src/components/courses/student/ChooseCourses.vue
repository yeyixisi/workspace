<template>
  <div class="pixel-choose-courses">
    <h1 class="pixel-title">选择课程</h1>
    
    <div class="pixel-search-form">
      <div class="pixel-form-row">
        <label class="pixel-label">课程名称：</label>
        <div class="pixel-input-container">
          <input 
            v-model="searchInputForm.courseName" 
            class="pixel-input" 
            placeholder="请输入课程名称"
          >
          <span class="input-shadow"></span>
        </div>
      </div>
      
      <div class="pixel-form-row">
        <label class="pixel-label">授课教师：</label>
        <div class="pixel-input-container">
          <input 
            v-model="searchInputForm.teacher" 
            class="pixel-input" 
            placeholder="请输入教师姓名"
          >
          <span class="input-shadow"></span>
        </div>
      </div>
      
      <button class="pixel-button pixel-primary" @click="onSearch">
        <span class="button-text">查询</span>
        <span class="button-shadow"></span>
      </button>
    </div>

    <div class="pixel-courses-table">
      <div class="pixel-table-header">
        <div class="pixel-table-cell" >课程名称</div>
        <div class="pixel-table-cell" >授课教师</div>
        <div class="pixel-table-cell" >上课时间</div>
        <div class="pixel-table-cell" >状态</div>
        <div class="pixel-table-cell" >操作</div>
      </div>
      
      <div class="pixel-table-body">
        <div v-for="(course, index) in filteredCourses" :key="index" class="pixel-table-row">
          <div class="pixel-table-cell" >{{ course.courseName }}</div>
          <div class="pixel-table-cell" :style="{fontSize: '20px'}">{{ course.teacherNickname }}</div>
          <div class="pixel-table-cell" >{{ course.time }}</div>
          <div class="pixel-table-cell" >
            <span class="pixel-tag" :class="course.status === '已结束' ? 'pixel-warning' : 'pixel-status-active'">
              {{ course.status }}
            </span>
          </div>
          <div class="pixel-table-cell" >
            <div class="button-group">
              <button class="pixel-button pixel-small" @click="checkDetail(course)">
                <span class="button-text">查看</span>
                <span class="button-shadow"></span>
              </button>
              <button class="pixel-button pixel-small pixel-primary" @click="handleSelect(course)">
                <span class="button-text">选择</span>
                <span class="button-shadow"></span>
              </button>
            </div>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { fetchAllCourses, selectCourse } from '@/stores/course'
import { useUserStore } from '@/stores/user'

const userStore = useUserStore()
const router = useRouter();
const courses = ref([])
const isLoading = ref(false);
const error = ref(null);

const searchInputForm = ref({
  courseName: '',
  teacher: ''
});
const searchForm = ref({
  courseName: '',
  teacher: ''
});

onMounted(() => {
  isLoading.value = true;
  
  fetchAllCourses()
    .then(data => {  
      if (Array.isArray(data)) {
        courses.value = data.map(item => ({
          courseName: item.courseName || item.name || '未知课程',
          teacherNickname: item.teacherNickname || '未知教师',
          time: item.time || '时间未安排',
          status: item.status || '进行中'
        }));
      } else {
        console.error('返回的数据不是数组:', data);
        courses.value = [];
      }
    })
    .catch(err => {
      console.error('获取课程失败:', err);
      error.value = '获取课程失败，请稍后重试';
    })
    .finally(() => {
      isLoading.value = false;
    });
});

const filteredCourses = computed(() => {
  if (!courses.value.length) return [];
  
  return courses.value.filter(course => {
    const nameMatch = course.courseName.toLowerCase().includes(
      searchForm.value.courseName.toLowerCase()
    );
    const teacherMatch = course.teacherNickname.toLowerCase().includes(
      searchForm.value.teacher.toLowerCase()
    );
    return nameMatch && teacherMatch;
  });
});

const onSearch = () => {
  searchForm.value = {...searchInputForm.value};
};

const checkDetail = (course) => {
  console.log('查看课程详情:', course);
};

const handleSelect = (course) => {
  if (course.status === '已结束') {
    alert(`课程 "${course.courseName}" 已结束，无法选择`);
    return;
  }
  
  if(confirm(`确定要选择课程 "${course.courseName}" 吗？`)) {
    const studentName = userStore.userInfo.name;
    
    selectCourse(course.courseName, studentName)
      .then(success => {
        if (success) {
          router.push({
            path: '/First/select',
            query: {
              courseName: course.courseName,
              teacher: course.teacher,
              time: course.time
            }
          });
        }
      })
      .catch(err => {
        console.error('选课失败:', err);
        alert('选课失败，请稍后重试');
      });
  } else {
    console.log('已取消选课');
  }
};
</script>

<style scoped>
.pixel-choose-courses {
  padding: 25px;
  background-color: #e4f0d0;
  font-family: 'Press Start 2P', cursive, sans-serif;
  color: #5a3921;
  font-size: 14px;
}

.pixel-title {
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  margin-bottom: 30px;
  font-size: 28px;
  text-align: center;
}

.pixel-search-form {
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  margin-bottom: 25px;
  align-items: center;
}

.pixel-form-row {
  display: flex;
  align-items: center;
  gap: 12px;
}

.pixel-label {
  font-size: 14px;
  color: #5a3921;
  min-width: 80px;
}

.pixel-input-container {
  position: relative;
  flex-grow: 1;
}

.pixel-input {
  position: relative;
  width: 100%;
  padding: 10px 15px;
  border: 3px solid #5a3921;
  background-color: #f5f5f5;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
  z-index: 2;
}

.input-shadow {
  position: absolute;
  top: 5px;
  left: 5px;
  right: -5px;
  bottom: -5px;
  background-color: #5a3921;
  z-index: 1;
}

.pixel-button {
  position: relative;
  padding: 10px 20px;
  border: none;
  background-color: #8fbc8f;
  color: white;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
  min-width: 80px;
}

.pixel-primary {
  background-color: #7da666;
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
  top: 5px;
  left: 5px;
  right: -5px;
  bottom: -5px;
  background-color: #5a3921;
  z-index: -1;
}

.button-text {
  position: relative;
  z-index: 1;
}

.pixel-small {
  padding: 6px 10px;
  font-size: 12px;
  min-width: 60px;
  flex-shrink: 0;
}

.pixel-courses-table {
  border: 4px solid #5a3921;
  box-shadow: 8px 8px 0 rgba(0, 0, 0, 0.2);
  background-color: #f5f5f5;
  font-size: 14px;
  width: 100%;
}

.pixel-table-header,
.pixel-table-row {
  display: grid;
  grid-template-columns: 10% 15% 35% 10% 30%; /* 自定义列宽 */
  align-items: center;
  text-align: center;
}

.pixel-table-header {
  background-color: #5a3921;
  color: white;
  font-size: 14px;
  padding: 15px 0;
}

.pixel-table-cell {
  padding: 15px 10px;
  font-size: 14px;
  text-align: center;
  word-break: break-word;
  box-sizing: border-box;
  overflow: hidden;
  text-overflow: ellipsis;
}

.pixel-table-body {
  max-height: 500px;
  overflow-y: auto;
}

.pixel-table-row {
  border-bottom: 2px solid #5a3921;
  padding: 12px 0;
}

.pixel-table-row:last-child {
  border-bottom: none;
}

.pixel-table-row:hover {
  background-color: #e4f0d0;
}

.pixel-tag {
  font-size: 12px;
  padding: 6px 10px;
  border-radius: 0;
  color: white;
  border: 2px solid #5a3921;
  box-shadow: 2px 2px 0 rgba(0, 0, 0, 0.2);
  display: inline-block;
}

.pixel-status-active {
  background-color: #7da666;
}

.pixel-warning {
  background-color: #e47a7a;
}

.button-group {
  display: flex;
  gap: 8px;
  justify-content: center;
  width: 100%;
  flex-wrap: wrap;
}

.loading-message,
.error-message {
  text-align: center;
  padding: 20px;
  font-size: 16px;
}

@media (max-width: 768px) {
  .pixel-table-cell {
    white-space: normal;
  }
  .button-group {
    flex-direction: column;
    gap: 5px;
  }
}

</style>