<template>
  <div class="stardew-profile-card">
    <div class="stardew-avatar-container">
      <img :src="userInfo.avatar" class="stardew-avatar" />
      <button class="stardew-button stardew-edit-btn" @click="$emit('edit-profile')">
        <span class="button-shadow"></span>
        ✏️
      </button>
    </div>
    
    <div class="stardew-user-content">
      <div class="stardew-user-header">
        <h2 class="stardew-username">{{ userInfo.nickname }}</h2>
        <div class="stardew-user-role">{{ roleDisplay }}</div>
      </div>
      
      <div class="stardew-user-details">
        <div class="detail-row">
          <span class="detail-label">用户名：</span>
          <span class="detail-value">{{ userInfo.name || '未设置' }}</span>
        </div>
        
        <div class="detail-row">
          <span class="detail-label">性别：</span>
          <span class="detail-value">
            {{ userInfo.gender === 'male' ? '男' : 
               userInfo.gender === 'female' ? '女' : '未设置' }}
          </span>
        </div>
        
        <div class="detail-row" v-if="userInfo.age">
          <span class="detail-label">年龄：</span>
          <span class="detail-value">{{ userInfo.age }}岁</span>
        </div>
        
        <div class="detail-row">
          <span class="detail-label">邮箱：</span>
          <span class="detail-value">{{ userInfo.email || '未设置' }}</span>
        </div>
        
        <div class="detail-row">
          <span class="detail-label">电话：</span>
          <span class="detail-value">{{ userInfo.phone || '未设置' }}</span>
        </div>
        
        <div class="detail-row" v-if="userInfo.studentId">
          <span class="detail-label">学号：</span>
          <span class="detail-value">{{ userInfo.studentId }}</span>
        </div>
        
        <div class="detail-row" v-if="userInfo.department">
          <span class="detail-label">院系：</span>
          <span class="detail-value">{{ userInfo.department }}</span>
        </div>
      </div>
      
      <div class="stardew-user-stats">
        <div class="stat-item">
          <span class="stat-icon">📚</span>
          <span>已选课程: {{ enrolledCoursesCount }}门</span>
        </div>
        <div class="stat-item">
          <span class="stat-icon">✅</span>
          <span>已完成: {{ completedCoursesCount }}门</span>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
defineProps({
  userInfo: {
    type: Object,
    default: () => ({
      name: '',
      avatar: '',
      nickname: '',
      gender: '',
      age: '',
      email: '',
      phone: '',
    })
  },
  roleDisplay: String,
  enrolledCoursesCount: Number,
  completedCoursesCount: Number
});

defineEmits(['edit-profile']);
</script>

<style scoped>
.stardew-profile-card {
  display: flex;
  padding: 20px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  border-radius: 8px;
  margin-bottom: 20px;
  width: 100%;
  box-shadow: 5px 5px 0 rgba(90, 57, 33, 0.2);
}

.stardew-avatar-container {
  position: relative;
  margin-right: 20px;
  flex-shrink: 0;
}

.stardew-avatar {
  width: 100px;
  height: 100px;
  border-radius: 50%;
  border: 3px solid #5a3921;
  object-fit: cover;
  image-rendering: pixelated;
  background-color: #f0e6d2;
}

.stardew-button {
  position: relative;
  padding: 6px 12px;
  background-color: #7da666;
  color: white;
  border: 2px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  cursor: pointer;
  transition: all 0.1s ease;
  box-shadow: 3px 3px 0 rgba(90, 57, 33, 0.2);
  margin-top: 10px;
}

.stardew-button:hover {
  transform: translate(1px, 1px);
  box-shadow: 2px 2px 0 rgba(90, 57, 33, 0.2);
}

.stardew-user-content {
  flex: 1;
}

.stardew-user-header {
  margin-bottom: 15px;
  padding-bottom: 10px;
  border-bottom: 2px dashed #8b5a2b;
}

.stardew-username {
  font-size: 22px;
  margin: 0 0 5px 0;
  color: #5a3921;
}

.stardew-user-role {
  font-size: 16px;
  color: #8b5a2b;
  font-style: italic;
}

.stardew-user-details {
  display: grid;
  grid-template-columns: repeat(2, 1fr);
  gap: 12px;
  margin-bottom: 15px;
}

.detail-row {
  display: flex;
  align-items: center;
}

.detail-label {
  font-weight: bold;
  min-width: 60px;
  color: #5a3921;
  margin-right: 8px;
}

.detail-value {
  color: #5a3921;
  
}

.stardew-user-stats {
  display: flex;
  gap: 20px;
  padding-top: 10px;
  border-top: 2px dashed #8b5a2b;
}

.stat-item {
  display: flex;
  align-items: center;
  font-size: 14px;
  color: #5a3921;
  background: rgba(245, 245, 220, 0.7);
  padding: 5px 10px;
  border-radius: 4px;
}

.stat-icon {
  margin-right: 5px;
}

@media (max-width: 500px) {
  .stardew-user-details {
    grid-template-columns: 1fr;
  }
  
  .stardew-profile-card {
    flex-direction: column;
    align-items: center;
  }
  
  .stardew-avatar-container {
    margin-right: 0;
    margin-bottom: 15px;
  }
}
</style>