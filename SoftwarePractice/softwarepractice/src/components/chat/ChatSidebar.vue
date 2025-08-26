<template>
  <el-aside class="stardew-sidebar-container">
    <!-- 一级功能栏 -->
    <div class="stardew-function-bar">
      <button
        v-for="item in functionItems"
        :key="item.key"
        :class="['stardew-function-btn', { active: item.key === activeFunction }]"
        @click="selectFunction(item.key)"
      >
        <el-badge
          :is-dot="(item.key === 'notification-list' && hasNotification) || 
                   (item.key === 'chat' && globalChatRedDot)"
          class="stardew-badge"
        >
          <el-icon :size="20">
            <component :is="item.icon" />
          </el-icon>
        </el-badge>
        <span>{{ item.label }}</span>
      </button>
    </div>

    <!-- 二级侧边栏 - 好友或聊天用户列表 -->
    <el-aside v-if="activeFunction === 'chat' || activeFunction === 'friend'" class="stardew-friend-list">
      <div
        v-for="user in currentUsers"
        :key="user.username"
        :class="['stardew-friend-item', { active: user.username === activeUsername }]"
        @click="handleSelect(user.username)"
      >
        <img :src="user.avatar || defaultAvatar" class="stardew-friend-avatar" />
        <span>{{ user.username }}</span>
        <el-badge 
          v-if="user.unread && activeFunction === 'chat'"
          is-dot 
          class="notification-dot"
        />
      </div>
    </el-aside>
  </el-aside>
</template>

<script setup>
import { computed } from 'vue'
import { ChatDotRound, UserFilled, Bell } from '@element-plus/icons-vue'

//无头像的默认头像
import defaultAvatar from '@/assets/icon/icon_user.png'

const props = defineProps({
  chatUsers: Array,
  friendUsers: Array,
  activeUsername: String,
  activeFunction: String,
  hasNotification: Boolean,      // 好友请求红点
  globalChatRedDot: Boolean      // 顶部总聊天红点
})

const emit = defineEmits(['select-user', 'change-function'])

const functionItems = [
  { key: 'chat', label: '消息', icon: ChatDotRound },
  { key: 'friend', label: '好友', icon: UserFilled },
  { key: 'notification-list', label: '通知', icon: Bell }
]

const currentUsers = computed(() => {
  return props.activeFunction === 'chat' ? props.chatUsers : props.friendUsers
})

function selectFunction(key) {
  emit('change-function', key)
}

function handleSelect(username) {
  emit('select-user', username)
}
</script>


<style scoped>
.stardew-sidebar-container {
  display: flex;
  height: 100%;
  background-color: #e4f0d0;
  border-right: 3px solid #5a3921;
}

.stardew-function-bar {
  width: 60px;
  display: flex;
  flex-direction: column;
  align-items: center;
  padding: 10px 0;
  background-color: #d4e2b8;
  border-right: 2px solid #5a3921;
}

.stardew-function-btn {
  width: 100%;
  padding: 12px 0;
  background: transparent;
  border: none;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  color: #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 10px;
  
  &.active {
    background-color: #7da666;
    color: white;
  }
  
  &:hover {
    background-color: #9ccc65;
  }
}

.stardew-badge :deep(.el-badge__content.is-dot) {
  background-color: #d87c7c;
}

.stardew-friend-list {
  width: 200px;
  padding: 10px;
  background-color: #f9f7e9;
  overflow-y: auto;
}

.stardew-friend-item {
  display: flex;
  align-items: center;
  padding: 8px;
  margin-bottom: 5px;
  cursor: pointer;
  color: #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  
  &.active {
    background-color: #7da666;
    color: white;
  }
  
  &:hover {
    background-color: #9ccc65;
  }
}

.stardew-friend-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 2px solid #5a3921;
  margin-right: 10px;
  object-fit: cover;
}
</style>