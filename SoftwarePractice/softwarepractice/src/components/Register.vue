<template>
  <div class="register">
    <el-card class="register-card">
      <template #header>
        <h2 style="text-align: center">注册新账号</h2>
      </template>

      <el-form
        ref="formRef"
        :model="form"
        :rules="rules"
        label-position="top"
        @keyup.enter="onRegister"
      >
        <el-form-item label="账号" prop="username">
          <el-input v-model="form.username" placeholder="请输入账号" prefix-icon="User" />
        </el-form-item>

        <el-form-item label="密码" prop="password">
          <el-input
            v-model="form.password"
            type="password"
            placeholder="请输入密码"
            show-password
            prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item label="确认密码" prop="confirmPassword">
          <el-input
            v-model="form.confirmPassword"
            type="password"
            placeholder="请再次输入密码"
            show-password
            prefix-icon="Lock"
          />
        </el-form-item>

        <el-form-item label="验证码" prop="code" v-if="captchaEnabled">
          <div class="captcha-box">
            <el-input v-model="form.code" placeholder="请输入验证码" />
            <img :src="captchaUrl" class="captcha-img" @click="refreshCaptcha" />
          </div>
        </el-form-item>

        <el-form-item>
          <el-button
            type="primary"
            :loading="loading"
            style="width: 100%"
            @click="onRegister"
          >
            {{ loading ? "注册中..." : "注册" }}
          </el-button>
          <div class="form-footer">
            <router-link to="/login">使用已有账号登录</router-link>
          </div>
        </el-form-item>
      </el-form>
    </el-card>

    <div class="footer">
      Copyright © 
    </div>
  </div>
</template>

<script setup>
import { ref, reactive, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { ElMessage, ElMessageBox } from 'element-plus'
import { getCodeImg, getCaptchaStatus, register } from '@/axios/requestLogin'

const router = useRouter()
const formRef = ref()
const loading = ref(false)
const captchaEnabled = ref(false)
const captchaUrl = ref('')

// 注册表单数据
const form = reactive({
  username: '',
  password: '',
  confirmPassword: '',
  code: '',
  uuid: ''
})

// 表单校验规则
const rules = reactive({
  username: [
    { required: true, message: '请输入账号', trigger: 'blur' },
    { min: 6, max: 15, message: '账号长度必须介于 6 和 15 之间', trigger: 'blur' }
  ],
  password: [
    { required: true, message: '请输入密码', trigger: 'blur' },
    { min: 5, max: 20, message: '密码长度必须介于 5 和 20 之间', trigger: 'blur' }
  ],
  confirmPassword: [
    { required: true, message: '请再次输入密码', trigger: 'blur' },
    {
      validator: (_, value, callback) => {
        if (value !== form.password) {
          callback(new Error('两次输入的密码不一致'))
        } else {
          callback()
        }
      },
      trigger: 'blur'
    }
  ],
  code: [
    {
      required: () => captchaEnabled.value,
      message: '请输入验证码',
      trigger: 'blur'
    }
  ]
})

// 获取验证码图片
function refreshCaptcha() {
  getCodeImg().then(res => {
    captchaUrl.value = `data:image/gif;base64,${res.img}`
    form.uuid = res.uuid
  })
}

// 注册提交逻辑
function onRegister() {
  formRef.value.validate(valid => {
    if (!valid) return
    loading.value = true
    console.log(form);
    register(form)
      .then(res => {
        console.log("注册："+res.code);
        if(res.code==200){
          ElMessageBox.alert(
          `<font color='green'>恭喜您，账号 <strong>${form.username}</strong> 注册成功！</font>`,
          '系统提示',
          { dangerouslyUseHTMLString: true }
        ).then(() => router.push('/login'))
        }else if(res.code==400){
          ElMessageBox.alert("验证码已过期")
        }else if(res.code==401){
          ElMessageBox.alert("验证码错误")
        }else if(res.code==402){
          ElMessageBox.alert("两次密码不一致")
        }else if(res.code==403){
          ElMessageBox.alert("用户名已存在")
        }
        
      })
      .catch(err => {
        loading.value = false
        if (captchaEnabled.value) refreshCaptcha()
        ElMessage.error(err.msg || '注册失败，请重试')
      })
  })
}

//初始化验证码状态和图片
onMounted(async () => {
  const status = await getCaptchaStatus()
  captchaEnabled.value = status.enabled
  if (captchaEnabled.value) {
    refreshCaptcha()
  }
})
</script>


<style scoped>
.register {
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
  height: 100vh;
  background-image: url('@/assets/Pic/异星晨昏线.jpg');
  background-size: cover;
  background-position: center;
  padding: 20px;
}

.register-card {
  width: 400px;
  padding: 30px;
  border-radius: 8px;
  /* box-shadow: 0 0 12px rgba(0, 0, 0, 0.1);
  background: rgba(255, 255, 255, 0.9); */
  /**
  透明度
  */
  opacity: 0.7;
}

.captcha-box {
  display: flex;
  gap: 10px;
  align-items: center;
}

.captcha-img {
  height: 38px;
  cursor: pointer;
  border-radius: 4px;
}

.form-footer {
  text-align: right;
  margin-top: 10px;
  font-size: 13px;
}

.footer {
  position: fixed;
  bottom: 0;
  width: 100%;
  text-align: center;
  padding: 10px 0;
  color: #fff;
  background: rgba(0, 0, 0, 0.3);
  font-size: 12px;
}
</style>
