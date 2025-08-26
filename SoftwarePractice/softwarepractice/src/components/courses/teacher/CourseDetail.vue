<template>
  <div class="pixel-course-detail">
    <div class="pixel-detail-card">
      <!-- 返回按钮 -->
      <button class="pixel-back-button" @click="goBack">
        <span class="button-icon">←</span>
        <span class="button-text">返回</span>
        <span class="button-shadow"></span>
      </button>
      
      <!-- 课程基本信息 -->
      <div class="pixel-course-header">
        <h1 class="pixel-title">{{ course.courseName }}</h1>
        <span class="pixel-tag" :class="'pixel-tag-' + getStatusType(course.status)">{{ course.status }}</span>
      </div>
      
      <!-- 课程详细信息 -->
      <div class="pixel-course-info">

        <div class="pixel-info-row">
          <span class="pixel-info-label">教师姓名：</span>
          <span class="pixel-info-value">{{ course.teacherNickname }}</span>
        </div>
        
        <div class="pixel-info-row">
          <span class="pixel-info-label">开课时间：</span>
          <span class="pixel-info-value">{{ course.time }}</span>
        </div>
        
        <div class="pixel-info-row">
          <span class="pixel-info-label">课程描述：</span>
          <span class="pixel-info-value">{{ course.description }}</span>
        </div>
        
        <!-- 课程资料（附件） -->
        <div class="pixel-media-section" v-if="course.attachments && course.attachments.length">
          <h3 class="pixel-subtitle">课程资料</h3>
          <div class="pixel-file-table">
            <div v-for="file in course.attachments" :key="file.name" class="pixel-file-row">
              <span class="pixel-file-name">{{ file.name }}</span>
              <span class="pixel-file-size">{{ file.size || '未知大小' }}</span>
              <button class="pixel-download-button" @click="downloadFile(file)">
                <span class="button-text">下载</span>
                <span class="button-shadow"></span>
              </button>
            </div>
          </div>
        </div>

      </div>
      
      <!-- 操作按钮 -->
      <div class="pixel-course-actions">
        <button class="pixel-button pixel-primary" @click="goToPublishWork">
          <span class="button-text">发布作业</span>
          <span class="button-shadow"></span>
        </button>
        <button class="pixel-button pixel-info" @click="viewWorks">
          <span class="button-text">查看作业</span>
          <span class="button-shadow"></span>
        </button>
        <button class="pixel-button pixel-warning" @click="editCourse">
          <span class="button-text">编辑课程</span>
          <span class="button-shadow"></span>
        </button>
        <button class="pixel-button pixel-success" @click="triggerVideoSelect">
          <span class="button-text">上传视频</span>
          <span class="button-shadow"></span>
        </button>
        <input ref="videoInput" type="file" accept="video/*" style="display:none" @change="handleVideoSelected" />
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'
import { fetchCourseDetail } from '@/stores/course.js'  // 你的请求函数
import { formatDate } from '@/Utils/dateUtil.js'
import { uploadCourseVideo } from '@/axios/requestVideo'

const router = useRouter()
const route = useRoute()

const getStatusType = (status) => {
  switch (status) {
    case '进行中': return 'success'
    case '未开始': return 'info'
    case '已结束': return 'warning'
    default: return ''
  }
}

const course = ref({
  courseName: '',
  startTime: '',
  endTime: '',
  time: '',
  teacherNickname: '',
  status: '',
  description: '',
  attachments: []
})

// 返回
const goBack = () => {
  router.back()
}

onMounted(() => {
  const courseId = route.query.courseId
  if (!courseId) {
    console.error('缺少课程ID')
    return
  }

  fetchCourseDetail(courseId).then(data => {
    course.value.courseName = data.name || '无'
    course.value.status = data.status || '未知'
    course.value.description = data.description || '无'
    course.value.teacherNickname = data.teacherNickName || '无'
    
    // 只处理attachments，图片和视频忽略
    course.value.attachments = data.attachments?.length ? data.attachments : [{ name: '课件.pdf', size: '1.2MB' }]

    course.value.startTime = data.startTime || data.startTimeISO || ''
    course.value.endTime = data.endTime || data.endTimeISO || ''

    // 格式化时间区间字符串
    course.value.time = `${formatDate(course.value.startTime)} - ${formatDate(course.value.endTime)}`

    const now = new Date()
    const startDate = new Date(start)
    const endDate = new Date(end)
    if (now < startDate) course.value.status = '未开始'
    else if (now > endDate) course.value.status = '已结束'
    else course.value.status = '进行中'
  }).catch(err => {
    console.error('获取课程详情失败', err)
  })
})

// 下载文件
const downloadFile = (file) => {
  console.log('下载文件:', file)
  // TODO: 根据 file.url 或 file.path 触发真实下载
}

// 发布作业
const goToPublishWork = () => {
  router.push({
    path: '/First/publish-work',
    query: {
      courseId: route.query.courseId || ''
    }
  })
}

// 查看作业，示例函数，自己实现
const viewWorks = () => {
  // 比如跳转作业列表页
  router.push({
    path: '/First/work-list',
    query: { courseId: route.query.courseId || '' }
  })
}

// 编辑课程
const editCourse = () => {
  router.push({
    path: '/First/edit-course',
    query: {
      editMode: 'true',
      course: JSON.stringify(course.value)
    }
  })
}

// 上传视频
const videoInput = ref(null)
const triggerVideoSelect = () => {
  videoInput.value && videoInput.value.click()
}
const handleVideoSelected = async (e) => {
  const file = e.target.files && e.target.files[0]
  if (!file) return
  const cid = route.query.courseId
  if (!cid) {
    alert('缺少课程ID')
    return
  }
  const form = new FormData()
  form.append('courseId', cid)
  form.append('file', file)
  try {
    const { data } = await uploadCourseVideo(form)
    if (data && data.code === 200) {
      alert('视频上传成功！')
      // 跳转到播放页
      router.push({ path: `/First/video/${cid}` })
    } else {
      alert(data?.msg || '上传失败')
    }
  } catch (err) {
    alert('上传失败')
    console.error(err)
  } finally {
    // 重置选择
    e.target.value = ''
  }
}
</script>


<style scoped>
.pixel-course-detail {
  padding: 20px;
  background-color: #e4f0d0;
  min-height: 100vh;
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.pixel-detail-card {
  max-width: 1000px;
  margin: 0 auto;
  background-color: #f5f5f5;
  border: 4px solid #5a3921;
  box-shadow: 8px 8px 0 rgba(0, 0, 0, 0.2);
  padding: 20px;
  position: relative;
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

.pixel-course-header {
  display: flex;
  align-items: center;
  gap: 20px;
  margin-bottom: 30px;
  flex-wrap: wrap;
}

.pixel-title {
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  font-size: 24px;
  margin: 0;
}

.pixel-tag {
  padding: 4px 12px;
  border: 3px solid #5a3921;
  font-size: 12px;
  position: relative;
}

.pixel-tag-success {
  background-color: #7da666;
  color: white;
}

.pixel-tag-info {
  background-color: #8fbc8f;
  color: white;
}

.pixel-tag-warning {
  background-color: #e6a23c;
  color: white;
}

.pixel-course-info {
  margin-bottom: 30px;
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
}

.pixel-info-value {
  flex: 1;
  color: #5a3921;
}

.pixel-subtitle {
  color: #5a3921;
  border-bottom: 3px solid #5a3921;
  padding-bottom: 5px;
  margin: 30px 0 15px 0;
  font-size: 18px;
}






.pixel-media-section {
  margin: 30px 0;
  padding: 20px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
}

.pixel-media-title {
  color: #5a3921;
  margin-bottom: 15px;
  font-size: 16px;
}

.pixel-carousel {
  display: flex;
  gap: 15px;
  overflow-x: auto;
  padding: 10px 0;
}

.pixel-carousel-item {
  min-width: 300px;
  height: 200px;
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
}

.pixel-carousel-image {
  width: 100%;
  height: 100%;
  object-fit: cover;
}

.pixel-video-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

.pixel-video-item {
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  padding: 10px;
  background-color: white;
}

.pixel-course-video {
  width: 100%;
  max-height: 200px;
  object-fit: cover;
  border: 2px solid #5a3921;
}

.pixel-video-title {
  margin-top: 8px;
  font-size: 12px;
  color: #5a3921;
  text-align: center;
}

.pixel-file-table {
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  background-color: white;
}

.pixel-file-row {
  display: flex;
  align-items: center;
  padding: 10px;
  border-bottom: 2px solid #5a3921;
}

.pixel-file-row:last-child {
  border-bottom: none;
}

.pixel-file-name {
  flex: 1;
  color: #5a3921;
  font-size: 12px;
}

.pixel-file-size {
  width: 80px;
  color: #5a3921;
  font-size: 12px;
  text-align: right;
  margin: 0 15px;
}

.pixel-download-button {
  position: relative;
  padding: 4px 8px;
  border: none;
  background-color: #7da666;
  color: white;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 10px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 2px solid #5a3921;
  box-shadow: 3px 3px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
}

.pixel-download-button:hover {
  background-color: #9ccc65;
}

.pixel-download-button:active {
  transform: translate(2px, 2px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
}

.pixel-course-actions {
  margin-top: 30px;
  padding-top: 20px;
  border-top: 3px solid #5a3921;
  display: flex;
  flex-wrap: wrap;
  gap: 15px;
  justify-content: flex-end;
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

.pixel-info {
  background-color: #8fbc8f;
}

.pixel-warning {
  background-color: #e6a23c;
}

.pixel-success {
  background-color: #67c23a;
}

.pixel-button:hover {
  background-color: #9ccc65;
}

.pixel-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
}


</style>