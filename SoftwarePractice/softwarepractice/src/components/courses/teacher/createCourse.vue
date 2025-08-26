<template>
  <div class="pixel-create-course">
    <h2 class="pixel-title">创建课程</h2>
  
    <div class="pixel-form">
      <div class="pixel-form-item">
        <label class="pixel-label">课程标题</label>
        <div class="pixel-input-container">
          <input 
            v-model="course.name" 
            class="pixel-input" 
            placeholder="请输入课程标题"
          >
          <span class="input-shadow"></span>
        </div>
      </div>
  
      <div class="pixel-form-item">
        <label class="pixel-label">课程描述</label>
        <div class="pixel-textarea-container">
          <textarea
            v-model="course.description"
            class="pixel-textarea"
            placeholder="请输入课程描述"
            rows="4"
          ></textarea>
          <span class="textarea-shadow"></span>
        </div>
      </div>
  
      <div class="pixel-form-item">
        <label class="pixel-label">开始时间</label>
        <div class="pixel-input-container">
          <input
            type="datetime-local"
            v-model="course.startTime"
            class="pixel-input"
          >
          <span class="input-shadow"></span>
        </div>
      </div>
  
      <div class="pixel-form-item">
        <label class="pixel-label">结束时间</label>
        <div class="pixel-input-container">
          <input
            type="datetime-local"
            v-model="course.endTime"
            class="pixel-input"
          >
          <span class="input-shadow"></span>
        </div>
      </div>
  
      <div class="pixel-form-item">
        <label class="pixel-label">附件上传</label>
        <div class="pixel-upload">
          <div class="pixel-upload-area">
            <div class="upload-icon">↑</div>
            <div class="upload-text">拖拽文件到此处或 <em>点击上传</em></div>
            <input 
              type="file" 
              @change="handleFileChange" 
              multiple
              class="file-input"
            >
          </div>
          <div class="file-list" v-if="course.attachments.length > 0">
            <div v-for="(file, index) in course.attachments" :key="index" class="file-item">
              {{ file.name }}
            </div>
          </div>
        </div>
      </div>
  
      <div class="pixel-form-actions">
        <button class="pixel-button pixel-primary" @click="submitCourseHandler">
          <span class="button-text">{{ isEditMode ? '更新课程' : '创建课程' }}</span>
          <span class="button-shadow"></span>
        </button>
        <button class="pixel-button" @click="resetForm">
          <span class="button-text">重置</span>
          <span class="button-shadow"></span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { ElMessage } from 'element-plus'
import { courseInitialState, submitCourse, handleFileUpload, resetCourse, updateCourse } from '@/stores/course'

const course = ref({ ...courseInitialState })
const router = useRouter()
const route = useRoute()
const isEditMode = ref(false)

// 提交课程
const submitCourseHandler = () => {
  const start = new Date(course.value.startTime)
  const end = new Date(course.value.endTime)
  if(course.value.name.length < 3) {
    ElMessage.error('课程名称长度至少为3个字符')
  }
  else if (start >= end) {
    ElMessage.error('结束时间必须晚于开始时间')
  }
  else if (start <= new Date()) {
    ElMessage.error('开始时间必须晚于当前时间')
  }
  else {
    const submitMethod = isEditMode.value ? updateCourse : submitCourse
    
    submitMethod(course.value).then(success => {
      if (success) {
        resetForm()
        router.push({ path: '/First/created-courses' })
        ElMessage.success(isEditMode.value ? '课程更新成功！' : '课程创建成功！')
      }
    })
  }
}

onMounted(() => {
  if (route.query.editMode && route.query.course) {
    try {
      const courseData = JSON.parse(route.query.course)
      course.value = {
        name: courseData.courseName,
        description: courseData.description || '',
        startTime: formatDateForInput(new Date(courseData.time.split(' - ')[0])),
        endTime: formatDateForInput(new Date(courseData.time.split(' - ')[1])),
        attachments: courseData.attachments || []
      }
      isEditMode.value = true
    } catch (error) {
      console.error('解析课程数据失败:', error)
      ElMessage.error('加载课程数据失败')
    }
  }
})

// 重置表单
const resetForm = () => {
  course.value = { ...courseInitialState }
}

// 处理文件上传
const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  files.forEach(file => {
    handleFileUpload({ file }, course.value)
  })
}

// 辅助函数：将Date对象转换为datetime-local输入所需的格式
const formatDateForInput = (date) => {
  return new Date(date.getTime() - (date.getTimezoneOffset() * 60000))
    .toISOString()
    .slice(0, 16)
}
</script>

<style scoped>
.pixel-create-course {
  background-color: #e4f0d0;
  color: #5a3921;
  max-width: 600px;
  margin: 40px auto;
  padding: 20px;
  border: 4px solid #5a3921;
  box-shadow: 8px 8px 0 rgba(0, 0, 0, 0.2);
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.pixel-title {
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  margin-bottom: 30px;
  font-size: 24px;
  text-align: center;
}

.pixel-form {
  display: flex;
  flex-direction: column;
  gap: 20px;
}

.pixel-form-item {
  display: flex;
  flex-direction: column;
  gap: 8px;
}

.pixel-label {
  font-size: 12px;
  color: #5a3921;
}

.pixel-input-container, .pixel-textarea-container {
  position: relative;
}

.pixel-input, .pixel-textarea {
  position: relative;
  width: 100%;
  padding: 8px 12px;
  border: 3px solid #5a3921;
  background-color: #f5f5f5;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  z-index: 2;
}

.pixel-textarea {
  min-height: 100px;
  resize: vertical;
}

.input-shadow, .textarea-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: 1;
}

.pixel-upload {
  margin-top: 10px;
}

.pixel-upload-area {
  position: relative;
  border: 3px dashed #5a3921;
  padding: 20px;
  text-align: center;
  cursor: pointer;
  background-color: rgba(143, 188, 143, 0.3);
}

.upload-icon {
  font-size: 24px;
  margin-bottom: 10px;
}

.upload-text {
  font-size: 12px;
}

.upload-text em {
  color: #5a3921;
  font-style: normal;
  text-decoration: underline;
}

.file-input {
  position: absolute;
  width: 100%;
  height: 100%;
  top: 0;
  left: 0;
  opacity: 0;
  cursor: pointer;
}

.file-list {
  margin-top: 10px;
}

.file-item {
  padding: 5px;
  background-color: #f5f5f5;
  border: 2px solid #5a3921;
  margin-bottom: 5px;
  font-size: 10px;
}

.pixel-form-actions {
  display: flex;
  gap: 15px;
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


</style>