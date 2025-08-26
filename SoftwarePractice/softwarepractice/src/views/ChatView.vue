<template>
  <div class="stardew-chat-container">
    <el-container class="stardew-chat-layout">
      <ChatSidebar
        :chatUsers="chatUsers"
        :friendUsers="friendUsers"
        :active-username="activeUser?.username"
        :active-function="activeFunction"
        :has-notification="notificationList.length > 0"
        :global-chat-red-dot="hasChatNotification"
        @select-user="handleSelect"
        @change-function="handleChangeFunction"
      />

      <el-container direction="vertical" class="stardew-main-panel">
        <!-- 通知列表 -->
        <template v-if="activeFunction === 'notification-list'">
          <el-main class="stardew-notification-window">
            <div v-if="notificationList.length === 0" class="stardew-empty">暂无好友请求</div>
            <div v-else class="stardew-notification-wrapper">
              <div
                v-for="(req, index) in notificationList"
                :key="index"
                class="stardew-notification-item"
              >
                <div class="stardew-notification-header">
                  <img :src="req.avatar || friendAvatar" class="stardew-notification-avatar" />
                  <span class="stardew-notification-name">{{ req.nickname }}（{{ req.username }}）</span>
                  <span class="stardew-notification-time">{{ formatTime(req.time) }}</span>
                </div>
                <div class="stardew-notification-actions">
                  <button class="stardew-button stardew-accept-btn" @click="handleFriendRequest('accept', req.username)">
                    接受
                    <span class="button-shadow"></span>
                  </button>
                  <button class="stardew-button stardew-reject-btn" @click="handleFriendRequest('reject', req.username)">
                    拒绝
                    <span class="button-shadow"></span>
                  </button>
                </div>
              </div>
            </div>
          </el-main>
        </template>

        <!-- 搜索好友界面 -->
        <template v-else-if="activeFunction === 'search-friend'">
          <el-main class="stardew-search-friend">
            <div class="search-container">
              <div class="search-bar">
                <el-input 
                  placeholder="输入用户名搜索..." 
                  v-model="searchInputText" 
                  @keyup.enter="handleSearch"
                />
              </div>
              <el-button 
                type="primary" 
                size="small" 
                @click="handleSearch"
                class="search-btn"
              >
                搜索
              </el-button>
            </div>
            
            <div class="user-list">
              <div v-for="user in searchResults" :key="user.username" class="user-card">
                <img :src="user.avatar || '/default-avatar.png'" class="user-avatar" />
                <div class="user-info">
                  <h4>{{ user.nickname || user.username }}</h4>
                  <p>@{{ user.username }}</p>
                </div>
                <el-button 
                  type="success" 
                  size="small" 
                  @click="sendFriendRequest(user.username)"
                  :disabled="isFriend(user.username)"
                >
                  {{ isFriend(user.username) ? '已是好友' : '添加好友' }}
                </el-button>
              </div>
              <div v-if="searchResults.length === 0 && hasSearched" class="stardew-empty">
                {{ searchInputText ? '未找到匹配的用户' : '请输入用户名进行搜索' }}
              </div>
            </div>
          </el-main>
        </template>

        <!-- 默认聊天界面 -->
        <template v-else>
          <ChatWindow ref="chatWindowRef" 
            :messages="messages" 
            :active-user="activeUser" />
          <ChatInput
            v-if="activeUser"
            :active-user="activeUser"
            @send="handleSend"
            @send-file="handleSendFile"
          />
        </template>
      </el-container>
    </el-container>
  </div>
</template>

<script setup>
import { ref, computed, onMounted, onUnmounted, watch } from 'vue'
import { ElMessage } from 'element-plus'
import ChatSidebar from '@/components/chat/ChatSidebar.vue'
import ChatWindow from '@/components/chat/ChatWindow.vue'
import ChatInput from '@/components/chat/ChatInput.vue'
import { MessageManager } from '@/stores/message'
import { wsClient } from '@/Utils/webSocketUtil'
import { useUserStore } from '@/stores/user'
import { getCookie } from '@/Utils/cookieUtil'
import { uploadFile } from '@/Utils/uploadFile.js'
import {
  fetchChatUsers,
  fetchFriendUsers,
  fetchMessages,
  fetchFriendRequests,
  returnFriendRequestAnswer,
  searchUsers
} from '@/axios/requestMessage'

// 当前登录用户
const userStore = useUserStore()
const username = computed(() => userStore.userInfo.name)

// 当前激活的功能模块（chat / friend / notification-list / search-friend）
const activeFunction = ref('chat')

// 当前聊天用户
const activeUser = ref(null)

// 当前消息列表
const messages = ref([])

// 聊天好友列表
const chatUsers = ref([])

// 所有好友列表
const friendUsers = ref([])

// 好友请求通知列表
const notificationList = ref([])

// 聊天消息红点状态
const hasChatNotification = ref(false)

// 搜索相关状态
const searchInputText = ref('')
const searchResults = ref([])
const hasSearched = ref(false)

// ref 关联 ChatWindow
const chatWindowRef = ref(null)

// 默认头像路径
const friendAvatar = '/default-avatar.png'

// 页面加载后初始化数据
onMounted(() => {
  // 延迟到用户信息恢复后再请求好友列表
  watch(() => userStore.isLoggedIn, (loggedIn) => {
    if (loggedIn) loadInitialData()
  }, { immediate: true })

  // 注册接收消息事件监听器
  window.addEventListener('new-chat-message', handleIncomingMessage)

  // 好友请求通知刷新监听器
  window.addEventListener('new-friend-request', handleNewFriendRequest)
})

// 页面卸载时移除事件监听器
onUnmounted(() => {
  window.removeEventListener('new-chat-message', handleIncomingMessage)
  window.removeEventListener('new-friend-request', handleNewFriendRequest)
})

// 初始化加载数据
function loadInitialData() {
  // 获取聊天好友
  fetchChatUsers({ username: username.value })
    .then(res => {
      chatUsers.value = res.friends || []
      console.log('聊天好友列表：', chatUsers.value)
    })
    .catch(err => {
      console.error('获取聊天好友失败', err)
      chatUsers.value = []
      ElMessage.error('加载聊天好友失败')
    })

  // 获取所有好友
  fetchFriendUsers({ username: username.value })
    .then(res => {
      friendUsers.value = res.friends || []
      console.log('所有好友列表：', friendUsers.value)
    })
    .catch(err => {
      console.error('获取所有好友失败', err)
      friendUsers.value = []
      ElMessage.error('加载好友列表失败')
    })

  // 加载好友请求通知
  loadNotifications()
}

// 接收到新聊天消息的处理函数
function handleIncomingMessage(event) {
  const { fromUsername, message, from = 'friend' } = event.detail || {}
  if (!fromUsername || !message) return

  if (from === 'friend') {
    // 如果当前没有激活聊天用户或消息不是当前聊天用户发来的，则设置红点提醒
    if (!activeUser.value || fromUsername !== activeUser.value.username) {
      hasChatNotification.value = true

      // 给对应聊天好友设置未读标记
      const target = chatUsers.value.find(u => u.username === fromUsername)
      if (target) {
        target.unread = true
      }
    } else {
      // 当前聊天用户就是发消息的人，直接显示消息
      hasChatNotification.value = false
      const msg = MessageManager.createReceivedMessage(fromUsername, message)
      msg.nickname = activeUser.value.nickname || activeUser.value.name
      messages.value.push(msg)
      chatWindowRef.value?.scrollToBottom()
    }
  }
}

// 收到新好友请求事件处理
function handleNewFriendRequest() {
  loadNotifications()
}

// 切换当前聊天用户
function handleSelect(toUsername) {
  const allUsers = [...chatUsers.value, ...friendUsers.value]
  activeUser.value = allUsers.find(u => u.username === toUsername)

  // 清除该用户红点
  const target = chatUsers.value.find(u => u.username === toUsername)
  if (target) {
    target.unread = false
  }

  hasChatNotification.value = false

  // 获取该用户的聊天记录
  fetchMessages({ 
    toUsername: toUsername,
    fromUsername: username.value
  }).then(res => {
    messages.value = res.data || []
    chatWindowRef.value?.scrollToBottom()
  })
}

// 切换功能模块
function handleChangeFunction(key) {
  if (activeFunction.value === key) return
  activeFunction.value = key

  if (key !== 'search-friend') {
    activeUser.value = null
    messages.value = []
  }

  // 重新加载对应模块数据
  switch (key) {
    case 'chat':
      fetchChatUsers({ username: username.value }).then(res => {
        chatUsers.value = res.friends || []
      })
      break
    case 'friend':
      fetchFriendUsers({ username: username.value }).then(res => {
        friendUsers.value = res.friends || []
      })
      break
    case 'notification-list':
      loadNotifications()
      break
    case 'search-friend':
      searchResults.value = []
      hasSearched.value = false
      break
  }
}

// 发送文本消息
function handleSend(content) {
  // 创建本地消息对象，先显示到聊天窗口
  const msg = MessageManager.createTextMessage('me', content)
  msg.nickname = userStore.userInfo.nickname || userStore.userInfo.name
  messages.value.push(msg)

  const token = getCookie('sands_ACCESS_TOKEN')

  // 使用 WebSocket 发送消息给服务器
  wsClient.send('/app/chat', {
    Authorization: `Bearer ${token}`,
    'X-Client-Type': 'web'
  }, {
    toUsername: activeUser.value.username,
    message: content,
    fromUsername: username.value,
    nickname: userStore.userInfo.nickname || userStore.userInfo.name
  })

  // 滚动到底部显示最新消息
  chatWindowRef.value?.scrollToBottom()
}

//上传文件并发送
async function handleSendFile(file) {
  try {
    const result = await uploadFile(file, 'chat', '/user/uploadFile');
    const fileUrl = result.url;
    let msg = null;

    if (file.type.startsWith('image/')) {
      msg = {
        from: 'me',
        type: 'image',
        text: fileUrl,
      };
    } else {
      msg = {
        from: 'me',
        type: 'file',
        text: file.name,
        fileUrl,
      };
    }

    messages.value.push(msg);

    const token = getCookie('sands_ACCESS_TOKEN');

    wsClient.send('/app/chat', {
      Authorization: `Bearer ${token}`,
      'X-Client-Type': 'web'
    }, {
      toUsername: activeUser.value.username,
      message: msg.type === 'image' ? `[图片] ${msg.text}` : `[文件] ${msg.text}`,
      fromUsername: username.value,
      nickname: userStore.userInfo.nickname || userStore.userInfo.name,
      fileUrl: fileUrl,
      fileType: file.type
    });

    chatWindowRef.value?.scrollToBottom();

  } catch (error) {
    ElMessage.error('文件上传失败');
    console.error(error);
  }
}


// 加载好友请求通知
function loadNotifications() {
  console.log('调用 loadNotifications，准备请求后端好友请求数据')
  const data = { username: username.value }
  fetchFriendRequests(data).then(res => {
    notificationList.value = res.friends || []
  }).catch(err => {
    console.error('加载通知失败', err)
    notificationList.value = []
  })
}

// 处理好友请求：统一接受/拒绝
function handleFriendRequest(action, requestUsername) {
  const data = {
    answer: action === 'accept' ? 'accept' : 'reject',
    from: requestUsername,  
    to: username.value
  }
  returnFriendRequestAnswer(data).then(() => {
    loadNotifications()
    ElMessage.success(`${action === 'accept' ? '接受' : '拒绝'}成功`)
  }).catch(err => {
    console.error(`${action === 'accept' ? '接受' : '拒绝'}失败`, err)
    ElMessage.error(`${action === 'accept' ? '接受' : '拒绝'}失败`)
  })
}

// 搜索用户
async function handleSearch() {
  if (!searchInputText.value.trim()) {
    ElMessage.warning('请输入搜索内容')
    return
  }
  
  try {
    const res = await searchUsers({ username: searchInputText.value.trim() })
    searchResults.value = res.users || []
    hasSearched.value = true
  } catch (error) {
    console.error('搜索失败:', error)
    ElMessage.error('搜索失败')
    searchResults.value = []
  }
}

// 发送好友请求
function sendFriendRequest(toUsername) {
  const token = getCookie('sands_ACCESS_TOKEN')
  const body = {
    fromUsername: username.value,
    toUsername: toUsername,
    type: 'friend_request',
    message: `${username.value} 请求添加你为好友`
  }

  wsClient.send(
    '/app/requestFriend',
    {
      Authorization: `Bearer ${token}`,
      'X-Client-Type': 'web'
    },
    body
  )

  ElMessage.success('好友请求已发送')
}

// 检查是否已是好友
function isFriend(username) {
  return friendUsers.value.some(u => u.username === username)
}

// 时间格式化（显示为本地时间）
function formatTime(time) {
  const date = new Date(time)
  return date.toLocaleString()
}
</script>

<style scoped>
/* ---------- 样式部分 ---------- */
.stardew-chat-container {
  height: 100vh;
  padding: 16px;
  background-color: #e4f0d0;
  box-sizing: border-box;
}

.stardew-chat-layout {
  height: 100%;
  border-radius: 0;
  overflow: hidden;
  border: 3px solid #5a3921;
  box-shadow: 6px 6px 0 rgba(90, 57, 33, 0.2);
  background-color: #f9f7e9;
}

.stardew-main-panel {
  background-color: #f9f7e9;
}

.stardew-notification-window {
  padding: 20px;
  background-color: #f9f7e9;
}

.stardew-empty {
  text-align: center;
  color: #8b5a2b;
  padding-top: 100px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 14px;
}

.stardew-notification-wrapper {
  display: flex;
  flex-direction: column;
  gap: 15px;
}

.stardew-notification-item {
  padding: 15px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  border-radius: 8px;
  box-shadow: 3px 3px 0 rgba(90, 57, 33, 0.2);
}

.stardew-notification-header {
  display: flex;
  align-items: center;
  margin-bottom: 10px;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  color: #5a3921;
}

.stardew-notification-avatar {
  width: 40px;
  height: 40px;
  border-radius: 50%;
  border: 2px solid #5a3921;
  margin-right: 10px;
  object-fit: cover;
}

.stardew-notification-name {
  flex: 1;
}

.stardew-notification-time {
  font-size: 10px;
  color: #8b5a2b;
}

.stardew-notification-actions {
  display: flex;
  justify-content: flex-end;
  gap: 10px;
}

.stardew-button {
  position: relative;
  padding: 8px 16px;
  font-size: 12px;
  background-color: #7da666;
  color: white;
  border: 3px solid #5a3921;
  border-radius: 0;
  cursor: pointer;
  transition: all 0.1s ease;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
  font-family: 'Press Start 2P', cursive, sans-serif;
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

.stardew-accept-btn {
  background-color: #7da666;
}

.stardew-reject-btn {
  background-color: #d87c7c;
}

/* 搜索好友界面样式 */
.stardew-search-friend {
  padding: 20px;
  background-color: #f9f7e9;
}

/* 搜索区域 */
.search-container {
  display: flex;
  justify-content: center;
  gap: 10px;
  margin: 20px auto;
  max-width: 500px;
  padding: 15px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  border-radius: 0;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

/* 搜索输入框 */
.search-bar {
  flex-grow: 1;
}

.search-bar :deep(.el-input__wrapper) {
  background-color: #f9f7e9;
  border: 3px solid #5a3921;
  border-radius: 0;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
}

/* 搜索按钮 */
.search-btn {
  border-radius: 0;
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
}

/* 用户列表 */
.user-list {
  margin-top: 30px;
  max-width: 650px;
  margin-left: auto;
  margin-right: auto;
  display: flex;
  flex-wrap: wrap;
  gap: 20px;
  justify-content: center;
}

/* 用户卡片 */
.user-card {
  display: flex;
  align-items: center;
  gap: 12px;
  width: 280px;
  padding: 10px 15px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  border-radius: 0;
  box-shadow: 3px 3px 0 rgba(90, 57, 33, 0.2);
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
}

/* 用户头像 */
.user-avatar {
  width: 48px;
  height: 48px;
  border-radius: 50%;
  border: 3px solid #5a3921;
  object-fit: cover;
}

/* 用户信息 */
.user-info {
  flex-grow: 1;
}

/* 让按钮字体小点 */
.user-card button {
  font-size: 10px;
}
</style>
