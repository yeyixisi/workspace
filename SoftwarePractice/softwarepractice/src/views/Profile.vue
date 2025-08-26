<template>
  <div class="stardew-person-page">
    <!-- 顶部导航栏 -->
    <div class="stardew-header">
      <div class="stardew-logo">个人中心</div>
      <div class="stardew-user-menu">
        <button class="stardew-button" @click="goBack">
          <span class="button-shadow"></span>
          返回
        </button>
      </div>
    </div>

    <!-- 主内容区 -->
    <div class="stardew-container">
      <!-- 用户信息卡片（现在会居中并铺满） -->
      <div class="profile-card-wrapper">
        <ProfileCard
          :user-info="userStore.userInfo"
          :role-display="roleDisplay"
          :enrolled-courses-count="enrolledCoursesCount"
          :completed-courses-count="completedCoursesCount"
          @edit-profile="showEditForm = true"  
        />
      </div>
      
      <!-- 课程信息 -->
      <div class="stardew-section">
        <h3 class="stardew-section-title">我的课程</h3>
        <div class="stardew-tabs">
      
            <button 
              class="stardew-tab"
              :class="{ active: activeTab === 'current' }"
              @click="activeTab = 'current'"
            >
              进行中
            </button>
            <button 
              class="stardew-tab"
              :class="{ active: activeTab === 'completed' }"
              @click="activeTab = 'completed'"
            >
              已结课
            </button>
        </div>
        
        <div class="stardew-courses-list">
          <CourseCard
            v-for="course in filteredCourses"
            :key="course.courseId"
            :course="course"
            :activeTab="activeTab"
            
          />
        </div>
      </div>
      
      <!-- 系统功能 -->
      <div class="stardew-section">
        <h3 class="stardew-section-title">系统功能</h3>
        <div class="stardew-feature-grid">
          <FeatureCard
            v-for="feature in availableFeatures"
            :key="feature.id"
            :feature="feature"
            @action="feature.action"
          />
        </div>
      </div>
    </div>

    <!-- 编辑表单模态框 -->
    <EditProfileForm
      v-if="showEditForm"
      :user-info="userStore.userInfo"
      @submit="handleUpdateProfile" 
      @close="showEditForm = false"
    />

    <!-- 底部状态栏 -->
    <div class="stardew-footer">
      <span>当前学期: 2023-2024学年春季学期</span>
    </div>

    <router-view />
  </div>
</template>

<script setup>
import { useUserStore } from '@/stores/user';
import { ref, computed, onMounted } from 'vue';
import { useRouter } from 'vue-router';
import { fetchChoosedCourses,fetchMyCourses } from '@/stores/course';
import ProfileCard from '@/components/Profile/ProfileCard.vue';
import CourseCard from '@/components/Profile/CourseCard.vue';
import FeatureCard from '@/components/Profile/FeatureCard.vue';
import EditProfileForm from '@/components/Profile/EditProfileForm.vue';


const userStore = useUserStore();
const router = useRouter();

// 当前激活的标签页
const activeTab = ref('current');
const showEditForm = ref(false);


// 课程数据
const courses = ref({
  current: [],
  completed: [],
});


onMounted(() => {
  userStore.initialize();

  if (!userStore.isLoggedIn) {
    router.push('/login'); // 自动跳转
  }else if (userStore.userInfo.role === 'student') {
    loadStudentCourses();
  }else if (userStore.userInfo.role === 'teacher') {
    loadTeacherCourses();
  }

  // 这里可以添加初始化逻辑，比如从API加载课程数据
});

/**学生**/
// 加载学生已选课程
const loadStudentCourses = () => {
  const studentName = userStore.userInfo.name;

  fetchChoosedCourses(studentName).then(choosed => {
  // 过滤已完成课程
  courses.value.completed = choosed.filter(c => c.status === '已结束');
  // 过滤未完成课程（比如状态不是已完成的都算未完成）
  courses.value.current = choosed.filter(c => c.status !== '已结束');

});

};



/**老师**/
const loadTeacherCourses = () => {
  const teacherName = userStore.userInfo.name;

  fetchMyCourses(teacherName).then(choosed => {
  // 过滤已完成课程
  courses.value.completed = choosed.filter(c => c.status === '已结束');
  // 过滤未完成课程（比如状态不是已完成的都算未完成）
  courses.value.current = choosed.filter(c => c.status !== '已结束');

});

};


// 根据用户角色显示的功能
const availableFeatures = computed(() => {
  const baseFeatures = [
    { id: 1, name: '返回主页', icon: '📊', action: goBackHome },
  ];
  
  if (userStore.userInfo.role?.toLowerCase() === 'student') {
    return [
      ...baseFeatures,
      { id: 2, name: '选课中心', icon: '➕', action: goToCourseSelection },
      { id: 3, name: '课表查询', icon: '📅', action: manageCoursesStudent },
      { id: 4, name: '我的作业', icon: '📝', action: manageWorkStudent }
    ];
  } else if (userStore.userInfo.role?.toLowerCase() === '') {
    return [
      ...baseFeatures,
      { id: 5, name: '课程管理', icon: '📚', action: manageCoursesTeacher },
      { id: 6, name: '作业管理', icon: '✏️', action: manageWorkTeacher }
    ];
  }
  
  return baseFeatures;
});

// 计算属性
const roleDisplay = computed(() => {
  return userStore.userInfo.role === 'student' ? '学生' : '教师';
});

const enrolledCoursesCount = computed(() => {
  return courses.value.current.length;
});

const completedCoursesCount = computed(() => {
  return courses.value.completed.length;
});

const filteredCourses = computed(() => {
  return courses.value[activeTab.value];
});


// 方法
const goBack = () => {
  router.go(-1);
};


// 更新个人信息方法
const handleUpdateProfile = (newData) => {
  // 分离头像和其他数据
  const { avatar, ...profileData } = newData;
  
  // 如果有新头像，先上传头像
  if (avatar) {
    if (!userStore.updateAvatar(avatar)) {
      alert('头像上传失败');
      return;
    }
  }
  
  // 更新其他个人信息
  if (userStore.updateUserInfo(profileData)) {
    showEditForm.value = false;
    alert('个人信息更新成功');
  } else {
    alert('个人信息更新失败');
  }
};

//返回首页
const goBackHome = () => {
  router.push({
    path: '/First/home'
  });
};

//学生
const manageCoursesStudent = () => {
  router.push({
    path: '/First/selected'
  });
};

const manageWorkStudent = () => {
  router.push({
    path: '/First/work'
  });
};

const goToCourseSelection = () => {
  router.push({
    path: '/First/select'
  });
};


//老师
const manageCoursesTeacher = () => {
  router.push({
    path: '/First/created-courses'
  });
};

const manageWorkTeacher = () => {
  router.push({
    path: '/First/published-works'
  });
};



</script>

<style scoped>
/* 全局样式 */
.stardew-person-page {
  min-height: 100vh;
  background-color: #e4f0d0;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40"><rect width="20" height="20" fill="%23d4e2b8"/><rect x="20" y="20" width="20" height="20" fill="%23d4e2b8"/></svg>');
  font-family: 'Press Start 2P', cursive, sans-serif;
  color: #5a3921;
  padding: 20px;
  box-sizing: border-box;
}

/* 顶部导航栏 */
.stardew-header {
  display: flex;
  justify-content: space-between;
  align-items: center;
  padding: 15px;
  background-color: #7da666;
  border: 3px solid #5a3921;
  margin-bottom: 20px;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

.stardew-logo {
  font-size: 20px;
  color: white;
  text-shadow: 2px 2px 0 #5a3921;
}

/* 主容器 */
.stardew-container {
  width: 100%;
  max-width: 80%;
  margin: 0 auto;
  background-color: #f9f7e9;
  border: 3px solid #5a3921;
  padding: 25px;
  box-shadow: 6px 6px 0 rgba(90, 57, 33, 0.2);
}

/* 用户卡片容器 - 新增的关键样式 */
.profile-card-wrapper {
  width: 100%;
  display: flex;
  justify-content: center;
  margin-bottom: 30px;
}

/* 内容区块 */
.stardew-section {
  margin-bottom: 30px;
}

.stardew-section-title {
  font-size: 20px;
  margin-bottom: 15px;
  padding-bottom: 5px;
  border-bottom: 2px solid #5a3921;
}

/* 标签页 */
.stardew-tabs {
  display: flex;
  margin-bottom: 15px;
  border-bottom: 3px solid #5a3921;
}

.stardew-tab {
  padding: 8px 15px;
  background-color: #d4e2b8;
  border: none;
  border-right: 3px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.2s;
}

.stardew-tab:last-child {
  border-right: none;
}

.stardew-tab.active {
  background-color: #7da666;
  color: white;
}

/* 课程列表 */
.stardew-courses-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(300px, 1fr));
  gap: 20px;
}

/* 功能网格 */
.stardew-feature-grid {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(150px, 1fr));
  gap: 15px;
}

/* 底部状态栏 */
.stardew-footer {
  margin-top: 30px;
  padding: 12px;
  background-color: #7da666;
  border: 3px solid #5a3921;
  display: flex;
  justify-content: space-between;
  font-size: 12px;
  color: white;
}

/* 按钮样式 */
.stardew-button {
  position: relative;
  padding: 8px 15px;
  background-color: #7da666;
  color: white;
  border: 3px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
  cursor: pointer;
  transition: all 0.1s ease;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

.stardew-button:hover {
  background-color: #8fbc8f;
}

.stardew-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(90, 57, 33, 0.2);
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

/* 响应式设计 */
@media (max-width: 768px) {
  .stardew-container {
    padding: 15px;
    max-width: 95%;
  }
  
  .stardew-courses-list {
    grid-template-columns: 1fr;
  }
  
  .stardew-feature-grid {
    grid-template-columns: repeat(2, 1fr);
  }
  
  .stardew-tabs {
    flex-wrap: wrap;
  }
  
  .stardew-tab {
    flex: 1;
    text-align: center;
    border-right: none;
    border-bottom: 3px solid #5a3921;
  }
}


</style>