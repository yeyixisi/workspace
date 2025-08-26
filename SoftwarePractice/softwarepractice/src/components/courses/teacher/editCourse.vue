<template>
  <div class="stardew-course-page">
    <!-- 顶部导航栏 -->
    <div class="stardew-header">
      <!-- 左侧显示：编辑还是创建标题 -->
      <div class="stardew-logo">{{ editMode ? '编辑课程' : '创建新课程' }}</div>
      <!-- 右侧返回按钮 -->
      <div class="stardew-user-menu">
        <button class="stardew-button" @click="goBack">
          <span class="button-shadow"></span>
          返回
        </button>
      </div>
    </div>

    <!-- 主体表单内容 -->
    <div class="stardew-content">
      <div class="stardew-form">

        <!-- 课程名称输入框 -->
        <div class="stardew-form-item">
          <label class="stardew-label">课程名称</label>
          <div class="input-wrapper">
            <!-- 双向绑定 course.courseName -->
            <input v-model="course.courseName" class="stardew-input" placeholder="请输入课程名称" />
            <!-- 输入框阴影层，制造像素风效果 -->
            <span class="input-shadow"></span>
          </div>
        </div>

        <!-- 课程介绍多行文本框 -->
        <div class="stardew-form-item">
          <label class="stardew-label">课程介绍</label>
          <div class="input-wrapper">
            <textarea
              v-model="course.description"
              class="stardew-input"
              rows="4"
              placeholder="请填写课程介绍"
            ></textarea>
            <span class="input-shadow"></span>
          </div>
        </div>

        <!-- 开课时间选择 -->
        <div class="stardew-form-item">
          <label class="stardew-label">开课时间</label>
          <div class="input-wrapper">
            <!-- 使用 datetime-local 输入类型 -->
            <input type="datetime-local" v-model="course.startTime" class="stardew-input" />
            <span class="input-shadow"></span>
          </div>
        </div>

        <!-- 结束时间选择 -->
        <div class="stardew-form-item">
          <label class="stardew-label">结束时间</label>
          <div class="input-wrapper">
            <input type="datetime-local" v-model="course.endTime" class="stardew-input" />
            <span class="input-shadow"></span>
          </div>
        </div>

        <!-- 附件上传 -->
        <div class="stardew-form-item">
          <label class="stardew-label">课程附件</label>
          <!-- 多选文件上传，未限制类型 -->
          <input type="file" multiple @change="onAttachmentChange" />
          <!-- 附件列表 -->
          <ul class="attachment-list">
            <li
              v-for="(file, idx) in course.attachments"
              :key="idx"
              class="attachment-item"
            >
              {{ file.name }}
              <!-- 删除附件按钮 -->
              <button @click="removeAttachment(idx)" class="pixel-delete-btn" aria-label="删除附件"></button>
            </li>
          </ul>
        </div>

        <!-- 提交和取消按钮 -->
        <div class="stardew-form-actions">
          <button class="stardew-button stardew-primary" @click="submitCourse">
            {{ editMode ? '保存修改' : '创建课程' }}
          </button>
          <button class="stardew-button" @click="goBack">取消修改</button>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, onMounted } from 'vue'
import { useRouter, useRoute } from 'vue-router'

// 路由实例
const router = useRouter()
const route = useRoute()

// 是否编辑模式，默认否（创建新课程）
const editMode = ref(false)

// 课程信息对象，所有表单数据绑定到这里
const course = ref({
  courseId: '',
  courseName: '',
  description: '',
  startTime: '',
  endTime: '',
  attachments: []   // 附件列表，文件对象数组
})

// 组件挂载时执行：检查路由参数，判断是否进入编辑模式，且解析传入课程数据
onMounted(() => {
  if (route.query.editMode === 'true' && route.query.course) {
    editMode.value = true
    try {
      // 从路由 query 解析课程 JSON 字符串
      const c = JSON.parse(route.query.course)
      course.value.courseId = c.courseId || ''
      course.value.courseName = c.courseName || ''
      course.value.description = c.description || ''
      // datetime-local 格式截取到分钟
      course.value.startTime = c.startTime ? c.startTime.slice(0, 16) : ''
      course.value.endTime = c.endTime ? c.endTime.slice(0, 16) : ''
      // 编辑时附件数据不处理（需要后端支持才能预加载文件）
      // 所以attachments初始化为空，用户可上传新的附件
      course.value.attachments = []
    } catch (e) {
      console.error('解析课程数据失败', e)
    }
  }
})

// 处理附件上传，直接追加文件对象
function onAttachmentChange(e) {
  const files = Array.from(e.target.files)
  course.value.attachments.push(...files)
  e.target.value = ''
}

// 删除指定索引附件
function removeAttachment(i) {
  course.value.attachments.splice(i, 1)
}

// 提交课程信息（此处只是示范，实际应调用 API）
function submitCourse() {
  console.log(editMode.value ? '编辑课程' : '新建课程', course.value)
  alert(editMode.value ? '课程修改成功！' : '课程创建成功！')
  router.back()
}

// 返回上一页
function goBack() {
  router.back()
}
</script>

<style scoped>
/* 页面整体样式，使用复古像素风颜色和边框 */
.stardew-course-page {
  background: #e8d2a6;
  border: 4px solid #5a3921;
  margin: 20px auto;
  max-width: 700px;
  box-shadow: 6px 6px 0 rgba(0,0,0,0.2);
  font-family: 'Press Start 2P', 'Zpix', 'Microsoft YaHei', '宋体', sans-serif;
}

/* 头部导航栏样式 */
.stardew-header {
  background: #a87d43;
  color: white;
  padding: 10px;
  display: flex;
  justify-content: space-between;
  align-items: center;
  border-bottom: 3px solid #5a3921;
}

.stardew-logo {
  font-size: 18px;
}

/* 主体内容区内边距 */
.stardew-content {
  padding: 20px;
}

/* 每个表单项底部外边距 */
.stardew-form-item {
  margin-bottom: 20px;
}

/* 标签样式，字体颜色和间距 */
.stardew-label {
  display: block;
  margin-bottom: 8px;
  color: #5a3921;
  font-size: 14px;
}

/* 输入框外层容器，便于绝对定位阴影 */
.input-wrapper {
  position: relative;
}

/* 输入框基础样式 */
.stardew-input {
  width: 100%;
  padding: 8px 12px;
  border: 3px solid #5a3921;
  background: #f5f5f5;
  font-size: 14px;
  position: relative;
  z-index: 2;
}

/* 输入框阴影层，营造像素风阴影效果 */
.input-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background: #5a3921;
  z-index: 1;
}

/* 附件列表外框，像素风多层阴影 */
.attachment-list {
  padding: 12px;
  background: #fff8e1;
  border: none;
  box-shadow:
    0 0 0 3px #5a3921,
    4px 4px 0 3px #7a5b30,
    8px 8px 0 3px #5a3921;
  list-style: none;
  margin-top: 10px;
}

/* 附件条目样式，背景和边框 */
.attachment-item {
  display: flex;
  justify-content: space-between;
  align-items: center;
  background: #f5f5f5;
  border: 3px solid #5a3921;
  margin-bottom: 8px;
  padding: 8px;
  font-size: 12px;
  box-shadow: 4px 4px 0 #7a5b30;
  position: relative;
  font-family: 'Press Start 2P', monospace;
  user-select: none;
}

/* 附件删除按钮同样用像素叉叉样式 */
.attachment-item > button {
  all: unset;
  cursor: pointer;
  position: relative;
  width: 18px;
  height: 18px;
  margin-left: 8px;
  filter: drop-shadow(1px 1px 0 #2d1f0a);
}
.attachment-item > button::before,
.attachment-item > button::after {
  content: '';
  position: absolute;
  left: 50%;
  top: 50%;
  width: 3px;
  height: 18px;
  background-color: #e60000;
  transform-origin: center;
  transform: translate(-50%, -50%) rotate(45deg);
  image-rendering: pixelated;
}
.attachment-item > button::after {
  transform: translate(-50%, -50%) rotate(-45deg);
}
.attachment-item > button:hover::before,
.attachment-item > button:hover::after {
  background-color: #ff3b3b;
}

/* 操作按钮容器，水平居中，间隔20px */
.stardew-form-actions {
  display: flex;
  justify-content: center;
  gap: 20px;
  margin-top: 30px;
}

/* 按钮基础样式 */
.stardew-button {
  padding: 8px 16px;
  background: #8fbc8f;
  color: white;
  border: 3px solid #5a3921;
  cursor: pointer;
  font-family: 'Press Start 2P', 'Zpix', 'Microsoft YaHei', '宋体', sans-serif;
  font-size: 14px;
  box-shadow: 4px 4px 0 rgba(0,0,0,0.2);
  user-select: none;
}

/* 悬停变色 */
.stardew-button:hover {
  background: #9ccc65;
}

/* 主按钮特殊背景色 */
.stardew-primary {
  background: #7da666;
}
</style>
