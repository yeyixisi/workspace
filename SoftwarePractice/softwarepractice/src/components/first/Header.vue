<script setup>
import { ref } from "vue";
import { useRouter } from "vue-router";
import { useUserStore } from '@/stores/user.js';
import login from "@/components/Login.vue";
import DayNightToggle from "@/components/DayNightToggle.vue";

const router = useRouter();
const userStore = useUserStore();
const emit = defineEmits(['themeChange']);

const goToHome = () => {
  router.push({
    path: '/First/home'
  });
};

const handleLogin = () => {
  router.push("/login");
};

const goToMessages = () => {
  router.push('/chat-view');
};

const handleCommand = (command) => {
  if (command === "logout") {
    userStore.logout();
  } else if (command === "Profile") {
    router.push("/Profile");
  } else {
    const path = command.startsWith("/") ? command : "/First/" + command;
    router.push(path);
  }
};
</script>

<template>
  <el-header class="pixel-header">
    <div class="pixel-logo">
      <img src="@/assets/Pic/狐狸1.gif" alt="Logo" />
    </div>
  
    <div class="pixel-buttons">
      <button class="pixel-button" @click="goToHome">
        首页
        <span class="button-shadow"></span>
      </button>
      <button class="pixel-button" @click="goToMessages">
        消息
        <span class="button-shadow"></span>
      </button>
    </div>

    <div class="pixel-login">
      <template v-if="!userStore.isLoggedIn">
        <button class="pixel-button primary" @click="handleLogin">
          Login
          <span class="button-shadow"></span>
        </button>
      </template>
      <template v-else>
        <div class="pixel-dropdown">
          <button class="pixel-avatar-button">
            <img class="pixel-avatar" :src="userStore.userInfo.avatar" alt="User Avatar" />
          </button>
          <div class="pixel-dropdown-menu">
            <button @click="handleCommand('Profile')" class="pixel-menu-item">个人中心</button>

            <template v-if="userStore.userInfo.role === 'student'">
              <button @click="handleCommand('select')" class="pixel-menu-item">选择课程</button>
              <button @click="handleCommand('selected')" class="pixel-menu-item">已选课程</button>
              <button @click="handleCommand('work')" class="pixel-menu-item">我的作业</button>
            </template>

            <template v-else-if="userStore.userInfo.role === 'teacher'">
              <button @click="handleCommand('created-courses')" class="pixel-menu-item">已创建课程</button>
              <button @click="handleCommand('published-works')" class="pixel-menu-item">已发布作业</button>
            </template>

            <button @click="handleCommand('logout')" class="pixel-menu-item">退出登录</button>
          </div>
        </div>
      </template>
    </div>
  </el-header>
</template>



<style scoped>
.pixel-header {
  display: flex;
  align-items: center;
  justify-content: space-between;
  padding: 10px 20px;
  background-color: #7da666;
  border-bottom: 4px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  position: relative;
  z-index: 100;
  box-shadow: 0 4px 0 rgba(0, 0, 0, 0.2);
}

.pixel-logo img {
  height: 40px;
  image-rendering: pixelated;
}

.pixel-buttons {
  display: flex;
  gap: 15px;
}

.pixel-login {
  display: flex;
  align-items: center;
  gap: 15px;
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

.pixel-button.primary {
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

.pixel-avatar-button {
  position: relative;
  padding: 0;
  border: none;
  background: none;
  cursor: pointer;
}

.pixel-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 3px solid #5a3921;
  box-shadow: 3px 3px 0 rgba(0, 0, 0, 0.2);
  image-rendering: pixelated;
  margin-right: 40px;
}

.pixel-dropdown {
  position: relative;
}

.pixel-dropdown-menu {
  position: absolute;
  right: 0;
  top: 100%;
  margin-top: 0;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  display: none;
  min-width: 120px;
  z-index: 1000;
}

.pixel-dropdown:hover .pixel-dropdown-menu {
  display: block;
  
}

pixel-dropdown:hover::after {
  content: "";
  position: absolute;
  bottom: -5px;
  left: 0;
  right: 0;
  height: 10px;
}

.pixel-menu-item {
  display: block;
  width: 100%;
  padding: 10px 15px;
  text-align: left;
  background: none;
  border: none;
  color: #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 10px;
  cursor: pointer;
  transition: background-color 0.2s;
}

.pixel-menu-item:hover {
  background-color: #9ccc65;
  color: white;
}


</style>