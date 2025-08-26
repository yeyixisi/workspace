// src/utils/work.js
import { ElMessage } from 'element-plus'
import { createWork, myWorks } from '@/axios/requestWork.js'
import { formatDate } from '@/Utils/dateUtil.js'
import { formatLocalDateTime } from '@/stores/course.js'
// 作业表单的初始状态
export const workInitialState = {
  courseId: '',
  courseName: '',
  teacherName: '',
  title: '',
  description: '',
  deadline: '',
  attachments: []
}

// 提交作业表单的逻辑
export const submitWork = (workData) => {
  if (!workData.title || !workData.deadline) {
    ElMessage.error('作业标题和截止时间为必填项')
    return
  }
  const formData = new FormData()

  // 添加常规字段
  formData.append('title', workData.title)
  formData.append('description', workData.description)
  formData.append('deadline', formatLocalDateTime(workData.deadline))
  formData.append('courseId', workData.courseId)
  

  // 添加文件附件
  workData.attachments.forEach(file => {
    formData.append('files', file.raw)
  })

  // 发起后端请求来创建作业
  createWork(formData).then(res => {
    console.log(res)
    if (res.code === 200) {
      ElMessage.success('作业发布成功！')
      return true
    } else {
      ElMessage.error('作业发布失败！')
    }
    return false
  })
}

// 获取教师的作业列表
export const fetchMyWorks = (teacherName) => {
  const data = { teacherName }
  return myWorks(data).then(res => {
    console.log(res)
    if (res.code === 200) {
      return res.myWorks.map(work => ({
        title: work.title,
        courseName: work.courseName,
        deadline: formatDate(work.deadline),
        status: work.status,
        ...work
      }))
    } else {
      return []
    }
  })
}

// 处理文件上传的逻辑
export const handleFileUpload = (option, work) => {
  console.log('文件上传：', option.file);
  work.attachments.push({
    name: option.file.name,
    raw: option.file || option.file.raw, // 存储原始文件对象
  });
  option.onSuccess();
};

// 重置作业表单数据
export const resetWork = () => ({
  title: '',
  description: '',
  deadline: '',
  attachments: []
});
