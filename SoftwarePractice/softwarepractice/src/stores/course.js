// src/utils/course.js
import { ElMessage } from 'element-plus'
import { createCourse, myCourses, getAllCourses, choosedCourses, chooseCourse, updateCourseRequest, getCourseDetail} from '@/axios/requestCourse.js'
import { formatDate } from '@/Utils/dateUtil.js'

// 课程表单的初始状态
export const courseInitialState = {
  name: '',
  description: '',
  startTime: '',
  endTime: '',
  attachments: []
}

export function formatLocalDateTime(date) {
  if (!(date instanceof Date)) {
    date = new Date(date);
  }
  return date.toISOString().replace('Z', '').replace('.000', '');
}


// 提交课程表单的逻辑
export const submitCourse = (courseData) => {
  if (!courseData.name || !courseData.startTime || !courseData.endTime) {
    ElMessage.error('课程标题、开始时间和结束时间为必填项')
    return
  }
  const formData = new FormData()

  // 添加常规字段
  formData.append('name', courseData.name)
  formData.append('description', courseData.description)
  formData.append('startTime', formatLocalDateTime(courseData.startTime))  
  formData.append('endTime', formatLocalDateTime(courseData.endTime))

  // 添加文件附件
  courseData.attachments.forEach(file => {
    formData.append('files', file.raw)
  })

  // 发起后端请求来创建课程
  return createCourse(formData).then(res => {
    if(res.code === 200){
      ElMessage.success('课程创建成功！')
      return true
    }else if(res.code === 400){
      ElMessage.error('课程创建失败,您创建过同名课程！')
    }else{
      ElMessage.error('课程创建失败！')
    }
    return false
  })
}
// 更新课程信息
export const updateCourse = (courseData) => {
  if (!courseData.name || !courseData.startTime || !courseData.endTime) {
    ElMessage.error('课程标题、开始时间和结束时间为必填项')
    return false
  }
  
  const formData = new FormData()
  
  // 添加常规字段
  formData.append('name', courseData.name)
  formData.append('description', courseData.description)
  formData.append('startTime', formatLocalDateTime(courseData.startTime))
  formData.append('endTime', formatLocalDateTime(courseData.endTime))
  
  // 添加文件附件
  courseData.attachments.forEach(file => {
    formData.append('files', file.raw)
  })
  
  return updateCourseRequest(formData).then(res => {
    if(res.code === 200){
      ElMessage.success('课程更新成功！')
      return true
    } else {
      ElMessage.error(res.message || '课程更新失败！')
      return false
    }
  }).catch(error => {
    if (error.response) {
      // 服务器返回错误响应
      ElMessage.error(`更新失败: ${error.response.data.message || '服务器错误'}`)
    } else if (error.request) {
      // 请求已发送但没有收到响应
      ElMessage.error('网络错误，请检查网络连接')
    } else {
      // 请求配置出错
      ElMessage.error(`请求错误: ${error.message}`)
    }
    return false
  })
}
// 获取当前课程状态
export const getCourseStatus = (startTime, endTime) => {
  const now = new Date()
  const start = new Date(startTime)
  const end = new Date(endTime)
  
  if (now < start) return '未开始'
  if (now > end) return '已结束'
  return '进行中'
}

// 获取课程详情
export const fetchCourseDetail = (courseId) => {
  if (!courseId) {
    ElMessage.error('课程ID不能为空')
    return Promise.reject('课程ID不能为空')
  }
  return getCourseDetail({ courseId }).then(res => {
    if (res.status === 'success') {
      return res.courseDetail
    } else {
      ElMessage.error(res.message || '获取课程详情失败')
      return Promise.reject(res.message || '获取课程详情失败')
    }
  }).catch(error => {
    ElMessage.error('请求异常，请稍后重试')
    return Promise.reject(error)
  })
}


//老师
// 获取教师的课程列表(教师昵称没有传)
export const fetchMyCourses = (teacherName) => {
  const data = { teacherName }
  return myCourses(data).then(res => {
    if (res.code === 200) {
      return res.myCourses.map(course => ({
        courseName: course.name,
        teacherNickname: course.teacherNickname,
        time: `${formatDate(course.startTimeISO)} - ${formatDate(course.endTimeISO)}`,
        status: getCourseStatus(course.startTimeISO, course.endTimeISO),
        ...course
      }))
    } else {
      return []
    }
  })
}

// 处理文件上传的逻辑
export const handleFileUpload = (option, course) => {
    console.log('文件上传：', option.file);
    course.attachments.push({
      name: option.file.name,
      raw: option.file || option.file.raw, // 存储原始文件对象
    });
    option.onSuccess();
};

  
// 重置课程表单数据
export const resetCourse = () => ({
  name: '',
  description: '',
  startTime: '',
  endTime: '',
  attachments: []
})




//学生
// 学生获取所有可选课程
export const fetchAllCourses = () => {
  return getAllCourses().then(res => {
    console.log('获取到的所有课程数据:', res)
    if (res.code === 200) {
      return res.Courses.map((course, i) => ({
        courseName: course.name,
        teacherNickname: res.teacherNickname[i], 
        time: `${formatDate(course.startTimeISO)} - ${formatDate(course.endTimeISO)}`,
        status: getCourseStatus(course.startTimeISO, course.endTimeISO),
        ...course
      }))
    } else {
      ElMessage.error('获取课程列表失败')
      return []
    }
  })
}


// 学生获取已选课程(教师昵称没有传)
export const fetchChoosedCourses = (studentName) => {
  const data = { studentName }
  return choosedCourses(data).then(res => {
     console.log('获取到的已选课程数据:', res)
    if (res.code === 200) {
      return res.choosedCourses.map(course => ({
        courseName: course.name,
        teacherNickname: course.teacherNickname,
        time: `${formatDate(course.startTimeISO)} - ${formatDate(course.endTimeISO)}`,
        status: getCourseStatus(course.startTimeISO, course.endTimeISO),
        ...course
      }))
    } else {
      ElMessage.error('获取课程列表失败')
      return []
    }
  })
}

//学生提交选课请求
export const selectCourse = (courseName,studentName) => {
 
  const data = { courseName,studentName }
  return chooseCourse(data).then(res => {
    console.log(res)
    if(res.code === 200){
      ElMessage.success('课程已提交，等待老师通过（已模拟通过）');
      return true
    }else if(res.code === 400){
      ElMessage.error('课程选择失败,您选择过同名课程！')
    }else{
      ElMessage.error('课程选择失败！')
    }
    return false
  })
}