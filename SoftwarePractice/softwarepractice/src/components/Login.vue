<template>
  <div class="stardew-background">
    <!-- 动态背景元素 -->
    <div class="sun"></div>
    <div class="moon"></div>

    <div class="clouds">
      <div class="cloud cloud1"></div>
      <div class="cloud cloud2"></div>
      <div class="cloud cloud3"></div>
      <div class="cloud cloud4"></div>
    </div>
    
    <!-- 主登录框 -->
    <div class="stardew-container">
      <!-- 标题装饰 -->
      <div class="stardew-title">
        <h1>登录</h1>
      </div>
      
      <form @submit.prevent="handleLogin" class="stardew-form">
        <!-- 用户名 -->
        <div class="input-group">
          <div class="input-icon">
            <img src="@/assets/icon/icon_user.png" width="24" height="24">
          </div>
          <input
            id="userName"
            type="text"
            v-model.trim="username"
            autofocus
            required
            placeholder="用户名"
          />
          <span class="validation">{{ nameTrip }}</span>
        </div>

        <!-- 密码 -->
        <div class="input-group">
          <div class="input-icon">
            <img src="@/assets/icon/icon_key.png" width="24" height="24">
          </div>
          <input
            id="password"
            type="password"
            v-model.trim="password"
            required
            placeholder="密码"
          />
          <span class="validation">{{ passwordTrip }}</span>
        </div>

        <!-- 按钮组 -->
        <div class="button-group">
          <button type="submit" class="stardew-button primary">
            <img src="@/assets/icon/icon_login.png" width="20" height="20">
            登录
          </button>
          <button type="reset" class="stardew-button secondary" @click="resetForm">
            <img src="@/assets/icon/icon_reload.png" width="20" height="20">
            清除
          </button>
        </div>

        <div v-if="msg" class="stardew-message">{{ msg }}</div>
      </form>
      
      <!-- 底部装饰 -->
      <div class="stardew-footer">
        <button class="stardew-button tertiary" type="button" @click="goToRegister">
          <img src="@/assets/icon/icon_add.png" width="20" height="20">
          注册
        </button>
      </div>
    </div>
  </div>
</template>

<script>
import { login } from "@/axios/requestLogin.js";
import { setCookie } from "@/Utils/cookieUtil.js";
import { useUserStore } from "@/stores/user";
import { useRouter } from "vue-router";

export default {
  setup() {
    const userStore = useUserStore();
    const router = useRouter();

    return {
      userStore,
      router
    };
  },
  data() {
    return {
      msg: "",
      username: "",
      password: "",
      nameTrip: "",
      passwordTrip: ""
    };
  },
  methods: {
    async handleLogin() {
      this.msg = "";
      if (this.username.length < 1 || this.username.length > 16) {
        this.nameTrip = "账号长度为 1-16 位！";
        return;
      } else {
        this.nameTrip = "✓";
      }

      if (this.password.length < 6) {
        this.passwordTrip = "密码长度必须大于 6 位！";
        return;
      } else {
        this.passwordTrip = "✓";
      }

      const params = {
        username: this.username,
        password: this.password
      };

      try {
        const res = await login(params);
        if (res.code === 200) {
          const { ACCESS_TOKEN, REFRESH_TOKEN } = res.data;
          setCookie("sands_ACCESS_TOKEN", ACCESS_TOKEN, 10);
          setCookie("sands_REFRESH_TOKEN", REFRESH_TOKEN, 10);
          this.userStore.login(ACCESS_TOKEN);
          this.$router.push("/First");
        } else {
          this.msg = res.message || "登录失败";
        }
      } catch (err) {
        console.error("登录失败：", err);
        this.msg = "服务器异常或网络错误";
      }

      this.password = "";
    },
    resetForm() {
      this.username = "";
      this.password = "";
      this.nameTrip = "";
      this.passwordTrip = "";
      this.msg = "";
    },
    goToRegister() {
      this.$router.push("/register");
    }
  }
};
</script>

<style scoped>
/* 基础样式 */
* {
  box-sizing: border-box;
  margin: 0;
  padding: 0;
}

/* 动态日夜背景样式 */
.stardew-background {
  position: fixed;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  overflow: hidden;
  font-family: 'Courier New', Courier, monospace;
  animation: dayCycle 30s infinite linear;
  z-index: 1;
  display: flex;
  justify-content: center;
  align-items: center;
}

/* 日夜循环背景 */
@keyframes dayCycle {
  25% { /* 日出 */
    background: linear-gradient(to bottom, #FFDAB9 0%, #FFA07A 50%, #87CEEB 100%);
  }
  40% { /* 正午 */
    background: linear-gradient(to bottom, #87CEEB 0%, #1E90FF 50%, #4682B4 100%);
  }
  65% { /* 傍晚 */
    background: linear-gradient(to bottom, #FF8C00 0%, #FF4500 50%, #8B0000 100%);
  }
  75%,100%,0% { /* 夜晚 */
    background: linear-gradient(to bottom, #191970 0%, #000080 50%, #000000 100%);
  }
}


/* 圆弧太阳轨迹 */
.sun {
  position: absolute;
  width: 80px;
  height: 80px;
  background: #FFD700;
  border-radius: 50%;
  box-shadow: 0 0 60px #FF8C00;
  z-index: 2;
  animation: sunOrbit 30s infinite linear;
}

@keyframes sunOrbit {
  0% { left: -5%; top: 49%; background: #FF4500; opacity: 0; box-shadow: 0 0 30px #FF4500; }

  26%{left:0.38%;top:49.28%;opacity:0.0; background: #FF7700;}
  27.00%{left:1.97%;top:46.25%;opacity:0.54;}
  28.00%{left:3.62%;top:43.32%;opacity:0.56;}
  29.00%{left:5.32%;top:40.49%;opacity:0.58;}
  30.00%{left:7.08%;top:37.77%;opacity:0.60;background: #FF8800; box-shadow: 0 0 70px #FF7700;}
  31.00%{left:8.89%;top:35.16%;opacity:0.62;}
  32.00%{left:10.75%;top:32.67%;opacity:0.64;}
  33.00%{left:12.66%;top:30.29%;opacity:0.66;}
  34.00%{left:14.62%;top:28.04%;opacity:0.68;}
  35.00%{left:16.61%;top:25.90%;opacity:0.70;}
  36.00%{left:18.65%;top:23.89%;opacity:0.72;}
  37.00%{left:20.73%;top:22.01%;opacity:0.74;}
  38.00%{left:22.84%;top:20.26%;opacity:0.76;}
  39.00%{left:24.99%;top:18.64%;opacity:0.78;}
  40.00%{left:27.16%;top:17.16%;opacity:0.80;background: #FF9900; box-shadow: 0 0 90px #FF8800;}
  41.00%{left:29.37%;top:15.81%;opacity:0.82;}
  42.00%{left:31.60%;top:14.60%;opacity:0.84;}
  43.00%{left:33.85%;top:13.53%;opacity:0.86;}
  44.00%{left:36.12%;top:12.59%;opacity:0.88;}
  45.00%{left:38.41%;top:11.80%;opacity:0.90;}
  46.00%{left:40.71%;top:11.16%;opacity:0.92;}
  47.00%{left:43.02%;top:10.65%;opacity:0.94;}
  48.00%{left:45.34%;top:10.29%;opacity:0.96;}
  49.00%{left:47.67%;top:10.07%;opacity:0.98;}
  50.00%{left:50.00%;top:10.00%;opacity:1.00;background: #FFD700; box-shadow: 0 0 120px #FFFF00;}

  51.00%{left:52.33%;top:10.07%;opacity:0.98;}
  52.00%{left:54.66%;top:10.29%;opacity:0.96;}
  53.00%{left:56.98%;top:10.65%;opacity:0.94;}
  54.00%{left:59.29%;top:11.16%;opacity:0.92;}
  55.00%{left:61.59%;top:11.80%;opacity:0.90;}
  56.00%{left:63.88%;top:12.59%;opacity:0.88;}
  57.00%{left:66.15%;top:13.53%;opacity:0.86;}
  58.00%{left:68.40%;top:14.60%;opacity:0.84;background: #FFAA00;}
  59.00%{left:70.63%;top:15.81%;opacity:0.82;}
  60.00%{left:72.84%;top:17.16%;opacity:0.80;background: #FF9900; box-shadow: 0 0 100px #FFAA00;}
  61.00%{left:75.01%;top:18.64%;opacity:0.78;}
  62.00%{left:77.16%;top:20.26%;opacity:0.76;}
  63.00%{left:79.27%;top:22.01%;opacity:0.74;}
  64.00%{left:81.35%;top:23.89%;opacity:0.72;}
  65.00%{left:83.39%;top:25.90%;opacity:0.70;}
  66.00%{left:85.38%;top:28.04%;opacity:0.68;background: #FF8800;}
  67.00%{left:87.34%;top:30.29%;opacity:0.66;}
  68.00%{left:89.25%;top:32.67%;opacity:0.64;}
  69.00%{left:91.11%;top:35.16%;opacity:0.62;}
  70.00%{left:92.92%;top:37.77%;opacity:0.60;background: #FF7700; box-shadow: 0 0 80px #FF7700;}
  71.00%{left:94.68%;top:40.49%;opacity:0;}


  100% { left: 112%; top: 49%; background: #FF4500; opacity: 0; box-shadow: 0 0 30px #FF4500; }

}



/* 夜晚月亮轨迹 - 直线 */
.moon {
  position: absolute;
  width: 60px;
  height: 60px;
  background: #F5F5F5;
  border-radius: 50%;
  box-shadow: 0 0 40px #ADD8E6;
  z-index: 2;
  opacity: 0;
  animation: moonOrbit 30s infinite linear;
}

@keyframes moonOrbit {
  0% { left: 50%; top: 5%; opacity: 1; }
  30% {
    left: -5%;
    top: 5%;
    opacity: 0;
  }
  70%{
    left: 95%;
    top: 5%;
    opacity: 0;
  }
  100% { left: 50%; top: 5%; opacity: 1; }
}



/* 云朵 *//* 云朵容器样式 */
.clouds {
  position: absolute;
  top: 0;
  left: 0;
  width: 100%;
  height: 100%;
  z-index: 2;
  overflow: hidden;
}

/* 更新云朵样式 - 更清晰版本 */
.cloud {
  position: absolute;
  background: rgba(255, 255, 255, 0.95); /* 提高不透明度 */
  border-radius: 50%;
  filter: blur(8px); /* 减少模糊度 */
  box-shadow: 
    0 0 15px rgba(255, 255, 255, 0.8),
    25px 15px 0 -10px rgba(255, 255, 255, 0.9),
    -15px 20px 0 -5px rgba(255, 255, 255, 0.7);
  animation: cloudMove 100s infinite linear;
  opacity: 0.95; /* 提高可见度 */
}

/* 云朵1 - 主云 */
.cloud1 {
  width: 180px;
  height: 80px;
  top: 15%;
  left: 5%;
  filter: blur(6px); /* 更清晰的边缘 */
}

/* 云朵2 - 中型云 */
.cloud2 {
  width: 140px;
  height: 60px;
  top: 25%;
  left: 60%;
  animation-duration: 120s;
  animation-delay: -30s;
}

/* 新增云朵3 - 小型清晰云 */
.cloud3 {
  width: 100px;
  height: 40px;
  top: 30%;
  left: 30%;
  filter: blur(4px); /* 最清晰的云 */
  animation-duration: 80s;
}

/* 新增云朵4 - 高空薄云 */
.cloud4 {
  width: 200px;
  height: 50px;
  top: 10%;
  left: 40%;
  filter: blur(5px);
  opacity: 0.85;
  animation-duration: 150s;
  animation-delay: -60s;
}

/* 更新动画 - 更平滑的移动 */
@keyframes cloudMove {
  0% { 
    transform: translateX(-200px) translateY(0) scale(1);
    opacity: 0.9;
  }
  50% {
    transform: translateX(calc(50vw + 100px)) translateY(5px) scale(1.02);
    opacity: 1;
  }
  100% { 
    transform: translateX(calc(100vw + 200px)) translateY(0) scale(1);
    opacity: 0.9;
  }
}

/* 云朵悬停效果 */
.cloud:hover {
  filter: blur(20px) brightness(1.1);
  transform: scale(1.05);
  transition: all 0.5s ease;
}

/* 响应式设计 */
@media (max-width: 400px) {
  .stardew-container {
    width: 90%;
    padding: 20px 15px;
  }
  
  .stardew-title h1 {
    font-size: 24px;
  }
  
  .input-group input {
    padding: 8px 12px;
  }
  
  .stardew-button {
    padding: 8px;
    font-size: 14px;
  }
}



/* 登录容器 - 更紧凑的设计 */
.stardew-container {
  width: 360px;
  padding: 25px;
  background-color: rgba(245, 231, 195, 0.95);
  border: 8px solid #A0522D;
  border-image: linear-gradient(45deg, #8B4513, #A0522D, #CD853F) 1;
  box-shadow: 
    0 0 20px rgba(0,0,0,0.3), 
    inset 0 0 15px rgba(210, 180, 140, 0.6);
  z-index: 10;
  border-radius: 8px;
  backdrop-filter: blur(2px);
}

/* 标题样式 */
.stardew-title {
  text-align: center;
  margin-bottom: 20px;
}

.stardew-title h1 {
  color: #5F2C27;
  font-size: 28px;
  text-shadow: 
    2px 2px 0 #D2B48C,
    3px 3px 0 rgba(95, 44, 39, 0.2);
  letter-spacing: 2px;
  font-weight: bold;
  font-family: 'Arial Rounded MT Bold', 'Arial', sans-serif;
}

/* 表单样式 - 更紧凑 */
.stardew-form {
  display: flex;
  flex-direction: column;
  gap: 18px;
}

.input-group {
  display: flex;
  align-items: center;
  gap: 10px;
  position: relative;
}

.input-icon {
  width: 32px;
  height: 32px;
  display: flex;
  align-items: center;
  justify-content: center;
  background-color: rgba(210, 180, 140, 0.5);
  border-radius: 50%;
  padding: 4px;
  box-shadow: 
    1px 1px 3px rgba(0,0,0,0.2),
    inset 1px 1px 3px rgba(255,255,255,0.5);
}

.input-group input {
  flex: 1;
  padding: 10px 15px;
  border: 2px solid #A0522D;
  background-color: rgba(249, 242, 224, 0.9);
  color: #5F2C27;
  font-family: 'Courier New', Courier, monospace;
  font-size: 15px;
  box-shadow: 
    inset 2px 2px 4px rgba(139, 69, 19, 0.2);
  transition: all 0.3s;
  border-radius: 5px;
}

.input-group input::placeholder {
  color: #A0522D;
  opacity: 0.7;
  font-style: italic;
}

.input-group input:focus {
  outline: none;
  border-color: #D2B48C;
  box-shadow: 
    inset 2px 2px 4px rgba(139, 69, 19, 0.2),
    0 0 10px rgba(255, 140, 0, 0.5);
}

.validation {
  position: absolute;
  right: -22px;
  color: #CD5C5C;
  font-size: 13px;
  height: 14px;
}

/* 按钮组样式 - 更紧凑 */
.button-group {
  display: flex;
  gap: 10px;
  margin-top: 15px;
}

.stardew-button {
  flex: 1;
  padding: 10px;
  border: none;
  font-family: 'Arial Rounded MT Bold', 'Arial', sans-serif;
  font-weight: bold;
  cursor: pointer;
  transition: all 0.2s;
  box-shadow: 
    3px 3px 0 rgba(95, 44, 39, 0.7),
    inset 1px 1px 2px rgba(255,255,255,0.3);
  position: relative;
  display: flex;
  align-items: center;
  justify-content: center;
  gap: 8px;
  font-size: 15px;
  border-radius: 5px;
}

.stardew-button:hover {
  transform: translate(-1px, -1px);
}

.stardew-button:active {
  transform: translate(2px, 2px);
  box-shadow: 
    1px 1px 0 rgba(95, 44, 39, 0.7);
}

.stardew-button img {
  filter: drop-shadow(1px 1px 1px rgba(0,0,0,0.3));
}

.primary {
  background: linear-gradient(to bottom, #FF8C00 0%, #D2691E 100%);
  color: #F5E7C3;
  text-shadow: 1px 1px 1px rgba(0,0,0,0.3);
}

.secondary {
  background: linear-gradient(to bottom, #F5DEB3 0%, #D2B48C 100%);
  color: #5F2C27;
}

.tertiary {
  background: linear-gradient(to bottom, #CD5C5C 0%, #8B4513 100%);
  color: #F5E7C3;
  text-shadow: 1px 1px 1px rgba(0,0,0,0.3);
}

/* 消息样式 */
.stardew-message {
  color: #F5E7C3;
  text-align: center;
  font-size: 14px;
  padding: 8px;
  margin-top: 10px;
  background-color: rgba(95, 44, 39, 0.9);
  border: 2px solid #CD5C5C;
  box-shadow: 
    inset 1px 1px 3px rgba(0,0,0,0.2);
  border-radius: 5px;
}

/* 页脚样式 - 更简洁 */
.stardew-footer {
  margin-top: 20px;
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}






</style>