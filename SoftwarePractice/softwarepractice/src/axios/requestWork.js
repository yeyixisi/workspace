import instance from './instance'

// 发布作业接口
export const createWork = (data) => {
  return instance({
    url: '/course/publishWork',
    method: 'post',
    data: data
  })
}

// 获取当前教师发布的作业列表
export const myWorks = (data) => {
  return instance({
    url: '/course/publishedWorks',
    method: 'post',
    data: data
  })
}
