// src/router/index.js
import { createRouter, createWebHistory } from 'vue-router';
import Home from '../components/Home.vue';
import Login from "@/components/Login.vue";
import Register from "@/components/Register.vue";
import First from "@/views/First.vue";
import Profile from '@/views/Profile.vue';
import WorkView from '../components/courses/WorkDetail.vue'; // 新增导入作业查看组件


const routes = [
  {
    path: '',
    redirect: '/First/home'
  },
  {
    path: '/',
    redirect: '/First/home'
  },

  ///First前缀下的路由
  {
    path: '/First',
    component: First,
    name: 'First',
    alias: ['/first'],
    meta: { requireAuth: false, myname: 'First' },
    children: [
      {//主页
        path: 'home',
        component: () => import('@/components/Home.vue'),
        meta: { childRoute: true }
      },
      {//学生已选课程
        path: 'selected',
        component: () => import('@/components/courses/student/SelectedCourses.vue'),
        meta: { childRoute: true }
      },
      {//学生选择课程
        path: 'select',
        component: () => import('@/components/courses/student/ChooseCourses.vue'),
        meta: { childRoute: true }
      },
      {//学生提交作业
        path: 'work',
        component: () => import('@/components/courses/student/MyWork.vue'),
        meta: { childRoute: true }
      },
      {//作业详情
        path: 'work-detail',
        component: () => import('@/components/courses/WorkDetail.vue'),
        meta: { childRoute: true }
      },
      {//老师发布新作业
        path: 'publish-work',
        component: () => import('@/components/courses/teacher/publishWork.vue'),
        meta: { childRoute: true }
      },
      {//老师创建新课程
        path: 'create-course',
        alias: ['/first/create-course'],
        component: () => import('@/components/courses/teacher/CreateCourse.vue'),
        meta: { childRoute: true }
      },
      {//老师已创建的课程
        path: 'created-courses',
        component: () => import('@/components/courses/teacher/CreatedCourses.vue'),
        meta: { childRoute: true }
      },
      {//老师已发布的作业
        path: 'published-works',
        component: () => import('@/components/courses/teacher/PublishedWorks.vue'),
        meta: { childRoute: true }
      },
      {//老师查看课程详情
        path: 'course-detail',
        component: () => import('@/components/courses/teacher/CourseDetail.vue'),
        meta: { childRoute: true }
      },
      {//老师编辑课程
        path: 'edit-course',
        component: () => import('@/components/courses/teacher/EditCourse.vue'),
        meta: { childRoute: true }
      },
      {//学生查看课程详情
        path: 'st-course-detail',
        component: () => import('@/components/courses/student/stCourseDetail.vue'),
        meta: { childRoute: true }
      },
      {//视频播放页，复用主页面布局
        path: 'video/:courseId',
        name: 'VideoPlayer',
        component: () => import('@/views/VideoPlayer.vue'),
        meta: { childRoute: true }
      }
    ]
  },

  //消息
  {
    path: '/message-list',
    name: 'MessageList',
    component: () => import('@/components/MessageList.vue'),
  },
  //消息主页
  {
    path: '/chat-view',
    name: 'Chat-View',
    component: () => import('@/views/ChatView.vue'),

  },
  //个人中心
  {
    path: '/profile',
    component: Profile
  },


  //登页
  {
    path: '/login',
    component: Login,
    name: 'Login',
    meta: { requireAuth: false, myname: 'Login' }
  },
  {
    path: '/Home',
    component: Home
  },
  {
    path: '/register',
    component: Register,
    meta: { requireAuth: false }
  },
  {
    path: '/work-view/:id', // 新增作业查看路由
    name: 'WorkView',
    component: WorkView
  }
];

const router = createRouter({
  history: createWebHistory(),  // 使用 HTML5 History 模式
  routes,  // 配置路由规则
});

router.beforeEach((to, from) => {
  if (to.meta.requireAuth === true) {//路由需要认证
    if (store.getters['User/isLogin'] === false) {
      return { name: 'Login' };//如果没有登录，跳转到登录页面
    }
    else return true;//放行，进入to.path页面
  }
  else return true;
});

export default router;