<template>
  <div class="pixel-publish-work">

    <!-- 返回按钮 -->
    <button class="pixel-back-button" @click="goBack">
      <span class="button-icon">←</span>
      <span class="button-text">返回</span>
      <span class="button-shadow"></span>
    </button>

    <h2 class="pixel-title">发布作业</h2>

    <div class="pixel-form">
      
      <!-- 作业标题输入框 -->
      <div class="pixel-form-item">
        <label class="pixel-label">作业标题</label>
        <div class="pixel-input-container">
          <input v-model="work.title" class="pixel-input" placeholder="请输入作业标题">
          <span class="input-shadow"></span>
        </div>
      </div>

      <!-- 作业描述输入框 -->
      <div class="pixel-form-item">
        <label class="pixel-label">描述</label>
        <div class="pixel-textarea-container">
          <textarea v-model="work.description" class="pixel-textarea" placeholder="请输入作业描述" rows="4"></textarea>
          <span class="textarea-shadow"></span>
        </div>
      </div>

      <!-- 截止时间选择 -->
      <div class="pixel-form-item">
        <label class="pixel-label">截止时间</label>
        <div class="pixel-input-container">
          <input type="datetime-local" v-model="work.deadline" class="pixel-input">
          <span class="input-shadow"></span>
        </div>
      </div>

      <!-- 附件上传区域 -->
      <div class="pixel-form-item">
        <label class="pixel-label">附件上传</label>
        <div class="pixel-upload">
          
          <!-- 上传区域，点击选择文件 -->
          <div class="pixel-upload-area">
            <div class="upload-icon">↑</div>
            <div class="upload-text">拖拽文件到此处或 <em>点击上传</em></div>
            <input type="file" @change="handleFileChange" multiple class="file-input">
          </div>

          <!-- 附件列表，展示已上传文件 -->
          <div class="file-list" v-if="work.attachments.length > 0">
            <div v-for="(file, index) in work.attachments" :key="index" class="file-item">
              
              <!-- 文件名，点击预览 -->
              <a href="#" @click.prevent="previewFile(file)" class="file-link">{{ file.name }}</a>
              
              <!-- 删除按钮 -->
              <span class="delete-icon" @click="removeFile(index)">✖</span>
            </div>
          </div>

        </div>
      </div>

      <!-- 操作按钮区 -->
      <div class="pixel-form-actions">
        <button class="pixel-button pixel-primary" @click="submitWorkHandler">
          <span class="button-text">发布作业</span>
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
import { submitWork, resetWork, handleFileUpload } from '@/stores/work.js'

const router = useRouter()
const route = useRoute()

// 响应式对象，存储作业信息
const work = ref({
  courseId: '',       // 关联课程ID
  courseName: '',     // 课程名称（可选）
  teacherName: '',    // 教师姓名（可选）
  title: '',          // 作业标题
  description: '',    // 作业描述
  deadline: '',       // 截止时间
  attachments: []     // 附件列表，存储文件对象
})

// 页面加载，提取路由参数中的课程ID
onMounted(() => {
  const courseId = route.query.courseId
  if (courseId) {
    work.value.courseId = courseId
  }
})

// 返回上一页
const goBack = () => {
  router.back()
}

// 处理文件上传，封装逻辑写在 stores/work.js 里
const handleFileChange = (e) => {
  const files = Array.from(e.target.files)
  files.forEach(file => {
    handleFileUpload({ file, onSuccess: () => {} }, work.value)
  })
}

// 删除附件
const removeFile = (index) => {
  work.value.attachments.splice(index, 1)
}

// 预览附件（新窗口打开）
const previewFile = (file) => {
  const url = URL.createObjectURL(file.raw || file)
  window.open(url, '_blank')
}

// 重置表单，保留课程信息
const resetForm = () => {
  const { courseId, courseName, teacherName } = work.value
  work.value = resetWork(work.value)
  work.value.courseId = courseId
  work.value.courseName = courseName
  work.value.teacherName = teacherName
}

// 提交发布作业
const submitWorkHandler = () => {
  if (!work.value.courseId) {
    alert('缺少课程ID，无法发布作业')
    return
  }
  submitWork(work.value).then(success => {
    if (success) {
      alert('作业发布成功')
      resetForm()
    }
  })
}
</script>

<style scoped>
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

.pixel-publish-work {
  max-width: 600px;
  margin: 40px auto;
  padding: 20px;
  background-color: #f5f5f5;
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
  justify-content: center;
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

.file-link {
  color: #5a3921;
  text-decoration: underline;
  cursor: pointer;
  margin-right: 8px;
  word-break: break-word;
}

.delete-icon {
  color: red;
  cursor: pointer;
  font-weight: bold;
  margin-left: 5px;
}

.delete-icon:hover {
  color: darkred;
}

</style>
