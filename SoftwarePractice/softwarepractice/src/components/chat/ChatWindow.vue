<template>
  <el-main class="stardew-chat-window">
    <div ref="chatWindow" class="stardew-chat-scroll">
      <div v-if="!activeUser" class="stardew-empty">请选择联系人开始聊天</div>
      <div v-else class="stardew-chat-wrapper">
        <div
          v-for="(msg, i) in messages"
          :key="i"
          :class="['stardew-message', msg.from === 'me' ? 'stardew-me' : 'stardew-friend']"
        >
          <div class="stardew-message-info">
            <template v-if="msg.from === 'me'">
              <img :src="userStore.userInfo.avatar || defaultAvatar" class="stardew-avatar" />
              <span class="stardew-nickname">{{ userStore.userInfo.nickname || userStore.userInfo.name }}</span>
            </template>
            <template v-else>
              <img :src="activeUser.avatar || defaultAvatar" class="stardew-avatar" />
              <span class="stardew-nickname">{{ activeUser.nickname || activeUser.username }}</span>
            </template>
          </div>

          <div class="stardew-message-content">
            <template v-if="msg.type === 'image'">
              <img :src="msg.url" class="stardew-chat-image" />
            </template>
            <template v-else-if="msg.type === 'file'">
              <a :href="msg.url" target="_blank" download>{{ msg.text }}</a>
            </template>
            <template v-else>
              {{ msg.text }}
            </template>
          </div>

          <span class="stardew-time">{{ formatTime(msg.timestamp) }}</span>
        </div>
      </div>
    </div>
  </el-main>
</template>


<script setup>
import { defineProps,ref, watch, nextTick } from 'vue'
import { useUserStore } from '@/stores/user.js'

//无头像的默认头像
import defaultAvatar from '@/assets/icon/icon_user.png'



const chatWindow = ref(null)
const userStore = useUserStore()

// 格式化时间函数
function formatTime(timestamp) {
  const date = new Date(timestamp)
  return date.toLocaleTimeString()
}

const props = defineProps({
  messages: Array,
  activeUser: Object
})

// 滚动到底部
function scrollToBottom() {
  nextTick(() => {
    setTimeout(() => {
      if (chatWindow.value) {
        chatWindow.value.scrollTop = chatWindow.value.scrollHeight
      }
    }, 20)
  })
}


// 监听消息变化自动滚动
watch(
  () => props.messages,
  () => {
    scrollToBottom()
  }
)


// 切换聊天对象也滚动
watch(
  () => props.activeUser,
  () => {
    scrollToBottom()
  }
)

// 暴露方法给父组件调用
defineExpose({
  scrollToBottom
})

</script>


<style scoped>
.stardew-chat-window {
  width: 100%;
  height: 100%;
  background-color: #f9f7e9;
  padding: 20px;
  box-sizing: border-box;
  overflow: hidden;
}

.stardew-empty {
  text-align: center;
  color: #8b5a2b;
  padding-top: 100px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
}

.stardew-chat-scroll {
  width: 100%;
  height: 100%;
  overflow-y: auto;
  scrollbar-width: none;
  
  &::-webkit-scrollbar {
    display: none;
  }
}

.stardew-chat-wrapper {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stardew-message {
  display: flex;
  flex-direction: column;
  max-width: 80%;
}

.stardew-message-info {
  display: flex;
  align-items: center;
  margin-bottom: 5px;
}

.stardew-avatar {
  width: 30px;
  height: 30px;
  border-radius: 50%;
  border: 2px solid #5a3921;
  object-fit: cover;
}

.stardew-nickname {
  margin-left: 8px;
  color: #5a3921;
  font-size: 18px;
  font-family: 'Press Start 2P', cursive, sans-serif;
}

.stardew-time {
  font-size: 10px;
  color: #8b5a2b;
  font-family: 'Press Start 2P', cursive, sans-serif;
  margin: 0 8px;
}

.stardew-message-content {
  padding: 12px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  border-radius: 8px;
  word-break: break-word;
}

.stardew-me {
  align-self: flex-end;
  
  .stardew-message-content {
    background-color: #7da666;
    color: white;
    border: 2px solid #5a3921;
    border-radius: 12px 12px 0 12px;
  }
  
  .stardew-message-info {
    flex-direction: row-reverse;
  }
}

.stardew-friend {
  align-self: flex-start;
  
  .stardew-message-content {
    background-color: #e4f0d0;
    color: #5a3921;
    border: 2px solid #5a3921;
    border-radius: 12px 12px 12px 0;
  }
}

.stardew-chat-image {
  max-width: 200px;
  border: 2px solid #5a3921;
  margin-top: 5px;
}

</style>