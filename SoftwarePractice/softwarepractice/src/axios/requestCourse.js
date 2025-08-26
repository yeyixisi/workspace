import instance from "./instance";
export const createCourse = (data) => {

    return instance({
        url: '/course/createCourse',
        method: 'post',
        data: data
    })
}

// 获取当前教师发布的课程列表
export const myCourses = (data) => {

    return instance({
        url: '/course/myCourses',
        method: 'post',
        data: data
    })
}

//学生获取所有可选课程
export const getAllCourses = () => {

    return instance({
        url: '/course/allCourses',
        method: 'post',

    })
}

// 获取学生已选课程列表
export const choosedCourses = (data) => {
    console.log(data)

    return instance({
        url: '/course/choosedCourses',
        method: 'post',
        data: data
    })
}

// 学生提交选课请求
export const chooseCourse = (data) => {
    console.log(data)

    return instance({
        url: '/course/chooseCourse',
        method: 'post',
        data: data
    })
}
// 更新课程信息
export const updateCourseRequest = (data) => {
    return instance({
        url: '/course/updateCourse',
        method: 'post',
        data: data
    })
}
// 获取课程详情
export const getCourseDetail = (data) => {
    return instance({
        url: '/course/courseDetail',
        method: 'post',
        data: data
    });
};