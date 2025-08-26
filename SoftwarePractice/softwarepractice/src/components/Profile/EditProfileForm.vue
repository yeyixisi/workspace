<template>
  <div class="stardew-modal-overlay" @click.self="closeModal">
    <div class="stardew-edit-form">
      <div class="stardew-form-header">
        <h3>编辑个人信息</h3>
        <div class="stardew-header-decoration"></div>
      </div>
      
      <form @submit.prevent="submitForm">
        <!-- 头像上传区域 -->
        <div class="form-group avatar-upload">
          <label class="stardew-label">头像</label>
          <div class="avatar-preview-container">
            <img :src="avatarPreview || userInfo.avatar" class="avatar-preview">
            <label class="stardew-upload-btn">
              <span class="button-shadow"></span>
              <input 
                type="file" 
                accept="image/*"
                @change="handleAvatarChange"
                class="file-input"
              >
              📷 选择图片
            </label>
          </div>
        </div>
        
        <!-- 昵称 -->
        <div class="form-group">
          <label class="stardew-label">昵称</label>
          <div class="stardew-input-container">
            <span class="input-decoration">»</span>
            <input 
              type="text" 
              v-model="formData.nickname" 
              class="stardew-input"
              maxlength="20"
            >
          </div>
        </div>
        
        <!-- 性别 -->
        <div class="form-group">
          <label class="stardew-label">性别</label>
          <div class="stardew-select-container">
            <span class="input-decoration">»</span>
            <select v-model="formData.gender" class="stardew-select">
              <option value="">请选择</option>
              <option value="male">男</option>
              <option value="female">女</option>
            </select>
          </div>
        </div>
        
        <!-- 年龄 -->
        <div class="form-group">
          <label class="stardew-label">年龄</label>
          <div class="stardew-input-container">
            <span class="input-decoration">»</span>
            <input 
              type="number" 
              v-model="formData.age" 
              class="stardew-input"
              min="1"
              max="100"
            >
          </div>
        </div>
        
        <!-- 邮箱 -->
        <div class="form-group">
          <label class="stardew-label">邮箱</label>
          <div class="stardew-input-container">
            <span class="input-decoration">»</span>
            <input 
              type="email" 
              v-model="formData.email" 
              class="stardew-input"
            >
          </div>
        </div>
        
        <!-- 电话 -->
        <div class="form-group">
          <label class="stardew-label">电话</label>
          <div class="stardew-input-container">
            <span class="input-decoration">»</span>
            <input 
              type="tel" 
              v-model="formData.phone" 
              class="stardew-input"
            >
          </div>
        </div>
        
        <!-- 操作按钮 -->
        <div class="form-actions">
          <button type="button" class="stardew-button stardew-cancel-btn" @click="closeModal">
            <span class="button-shadow"></span>
            ❌ 取消
          </button>
          <button type="submit" class="stardew-button stardew-submit-btn">
            <span class="button-shadow"></span>
            💾 保存
          </button>
        </div>
      </form>
    </div>
  </div>
</template>

<script setup>
import { ref, watch } from 'vue';
import { useUserStore } from '@/stores/user';

const props = defineProps({
  userInfo: {
    type: Object,
    required: true
  }
});

const emit = defineEmits(['submit', 'close']);
const userStore = useUserStore();

const formData = ref({
  avatar: null,
  nickname: props.userInfo.nickname || '',
  gender: props.userInfo.gender || '',
  age: props.userInfo.age || '',
  email: props.userInfo.email || '',
  phone: props.userInfo.phone || ''
});

const avatarPreview = ref(null);

const handleAvatarChange = (e) => {
  const file = e.target.files[0];
  if (file) {
    if (!file.type.match('image.*')) {
      alert('请选择图片文件！');
      return;
    }
    if (file.size > 2 * 1024 * 1024) {
      alert('图片大小不能超过2MB！');
      return;
    }
    
    formData.value.avatar = file;
    avatarPreview.value = URL.createObjectURL(file);
  }
};

const submitForm = () => {
  if (!formData.value.nickname) {
    alert('昵称不能为空！');
    return;
  }
  if (formData.value.email && !formData.value.email.includes('@')) {
    alert('请输入有效的邮箱地址！');
    return;
  }

  let avatarPromise = Promise.resolve(true);


  // 如果有头像文件，调用更新头像的API
  if (formData.value.avatar) {
    avatarPromise = userStore.updateAvatar(formData.value.avatar);
  }

  avatarPromise.then(success => {
    if (!success) {
      alert('头像上传失败');
      return;
    }

    // 更新用户信息，排除头像字段
    const { avatar, ...otherData } = formData.value;
    const infoSuccess = userStore.updateUserInfo(otherData);

    if (infoSuccess) {
      emit('submit',otherData);
    } else {
      alert('个人信息更新失败');
    }
  });
};


const closeModal = () => {
  emit('close');
};

watch(() => props.userInfo, (newVal) => {
  formData.value = {
    avatar: null,
    nickname: newVal.nickname || '',
    gender: newVal.gender || '',
    age: newVal.age || '',
    email: newVal.email || '',
    phone: newVal.phone || ''
  };
  avatarPreview.value = null;
}, { deep: true });
</script>


<style scoped>
/* 星露谷物语风格模态框 */
.stardew-modal-overlay {
  position: fixed;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-color: rgba(0, 0, 0, 0.7);
  display: flex;
  justify-content: center;
  align-items: center;
  z-index: 1000;
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.stardew-edit-form {
  background-color: #e4f0d0;
  border: 4px solid #5a3921;
  border-radius: 12px;
  padding: 25px;
  width: 90%;
  max-width: 500px;
  box-shadow: 
    8px 8px 0 rgba(90, 57, 33, 0.3),
    inset 0 0 0 2px #f9f7e9;
  position: relative;
}

.stardew-form-header {
  position: relative;
  margin-bottom: 20px;
}

.stardew-form-header h3 {
  color: #5a3921;
  margin: 0 0 10px 0;
  text-align: center;
  font-size: 20px;
  text-shadow: 2px 2px 0 rgba(90, 57, 33, 0.2);
}

.stardew-header-decoration {
  height: 4px;
  background: linear-gradient(90deg, transparent, #8b5a2b, transparent);
  margin: 0 auto;
  width: 80%;
}

/* 表单元素样式 */
.form-group {
  margin-bottom: 20px;
}

.stardew-label {
  display: block;
  margin-bottom: 8px;
  color: #5a3921;
  font-weight: bold;
  font-size: 18px;
}

.stardew-input-container,
.stardew-select-container {
  position: relative;
  width: 100%;
}

.input-decoration {
  position: absolute;
  left: 10px;
  top: 50%;
  transform: translateY(-50%);
  color: #8b5a2b;
  font-size: 16px;
}

.stardew-input,
.stardew-select {
  width: 100%;
  padding: 10px 15px 10px 30px;
  border: 2px solid #5a3921;
  border-radius: 6px;
  background-color: #f9f7e9;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 15px;
  color: #5a3921;
  box-shadow: inset 2px 2px 0 rgba(90, 57, 33, 0.1);
}

.stardew-input:focus,
.stardew-select:focus {
  outline: none;
  border-color: #7da666;
  box-shadow: 0 0 0 2px rgba(125, 166, 102, 0.5);
}

/* 头像上传区域 */
.avatar-upload {
  text-align: center;
}

.avatar-preview-container {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 10px;
}

.avatar-preview {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 3px solid #5a3921;
  object-fit: cover;
  background-color: #f0e6d2;
  box-shadow: 3px 3px 0 rgba(90, 57, 33, 0.2);
}

.stardew-upload-btn {
  position: relative;
  display: inline-block;
  padding: 8px 15px;
  background-color: #7da666;
  color: white;
  border: 2px solid #5a3921;
  border-radius: 6px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 15px;
  cursor: pointer;
  transition: all 0.1s ease;
  box-shadow: 3px 3px 0 rgba(90, 57, 33, 0.2);
}

.stardew-upload-btn:hover {
  background-color: #8fbc8f;
  transform: translate(1px, 1px);
  box-shadow: 2px 2px 0 rgba(90, 57, 33, 0.2);
}

.stardew-upload-btn .button-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  border-radius: 6px;
  z-index: -1;
}

.file-input {
  display: none;
}

/* 按钮样式 */
.form-actions {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin-top: 30px;
}

.stardew-button {
  position: relative;
  padding: 10px 20px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 18px;
  cursor: pointer;
  border: none;
  border-radius: 6px;
  transition: all 0.1s ease;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

.stardew-button .button-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  border-radius: 6px;
  z-index: -1;
}

.stardew-button:hover {
  transform: translate(2px, 2px);
  box-shadow: 2px 2px 0 rgba(90, 57, 33, 0.2);
}

.stardew-button:active {
  transform: translate(4px, 4px);
  box-shadow: none;
}

.stardew-cancel-btn {
  background-color: #d4a5a5;
  color: #5a3921;
}

.stardew-submit-btn {
  background-color: #7da666;
  color: white;
}

/* 响应式设计 */
@media (max-width: 500px) {
  .stardew-edit-form {
    padding: 15px;
  }
  
  .form-actions {
    flex-direction: column;
    gap: 10px;
  }
  
  .stardew-button {
    width: 100%;
  }
}


</style>