<template>
  <el-footer class="stardew-chat-input">
    
    <!-- 表情选择器 -->
    <div ref="emojiWrapper" class="stardew-emoji-wrapper">
      <button class="stardew-button" @click="toggleEmojiPicker">
        😄
        <span class="button-shadow"></span>
      </button>

      <div v-if="showEmojiPicker" class="stardew-emoji-picker">
        <div class="stardew-emoji-list">
          <button
            v-for="(emoji, index) in emojis"
            :key="index"
            class="stardew-emoji-item"
            @click="insertEmoji(emoji)"
          >
            {{ emoji }}
          </button>
        </div>
      </div>
    </div>

    <!-- 文件上传 -->
    <el-upload
      :auto-upload="false"
      :show-file-list="false"
      action="#"
      :on-change="handleSendFile"
    >
      <button class="stardew-button">
        📎
        <span class="button-shadow"></span>
      </button>
    </el-upload>

    <!-- 输入框 -->
    <el-input
      ref="inputRef"
      v-model="text"
      placeholder="请输入消息"
      @keyup.enter="send"
      class="stardew-input-box"
    />

    <!-- 发送按钮 -->
    <button 
      class="stardew-button stardew-send-btn" 
      @click="send" 
      :disabled="!text.trim()"
    >
      🚀
      <span class="button-shadow"></span>
    </button>
  </el-footer>
</template>

<script setup>
import { ref, nextTick } from 'vue'
import { onClickOutside } from '@vueuse/core'
import { getCookie } from '@/Utils/cookieUtil.js'
import { useUserStore } from '@/stores/user.js'

const props = defineProps({
  activeUser: {
    type: Object,
    required: true
  }
})

const emit = defineEmits(['send', 'send-file'])

// 表情数组
const emojis = [
  '😀', '😃', '😄', '😁', '😆', '😅', '😂', '🤣', 
  '🥲', '🥹', '🤕', '😊', '😇', '🙂', '🙃', '😉',
  '😌', '😍', '🥰', '😘', '😗', '😙', '😚', '😋',
  '😛', '😝', '😜', '🤪', '🤨', '🧐', '🤓', '😎',
  '🥸', '🤩', '🥳', '😏', '😒', '😞', '😔', '😟',
  '😕', '🙁', '☹️', '😣', '😖', '😫', '😩', '🥺',
  '😢', '😭', '😤', '😠', '😡', '🤬', '🤯', '😳',
  '🥵', '🥶', '😱', '😨', '😰', '😥', '😓', '🫣',
  '🤗', '🫡', '🤔', '🫢', '🤭', '🤫', '🤥', '😶',
  '🫠', '😐', '🫤', '😑', '😬', '🙄', '😯', '😦',
  '😧', '😮', '😲', '🥱', '😴', '🤤', '😪', '😵',
  '🫥', '🤐', '🥴', '🤢', '🤮', '🤧', '😷', '🤒',
  '🫶', '💪', '👋', '🤚', '🖐️', '✋', '🖖', '🙌',
  '👌', '🤌', '🤏', '✌️', '🤞', '🫰', '🤟', '🤘',
  '🤙', '👈', '👉', '👆', '🖕', '👇', '☝️', '👍',
  '👎', '✊', '👊', '🤛', '🤜', '👏', '🫶'
]

const text = ref('')
const showEmojiPicker = ref(false)
const emojiWrapper = ref(null)
const inputRef = ref(null)
const userStore = useUserStore()

// 点击外部关闭表情选择器
onClickOutside(emojiWrapper, () => {
  showEmojiPicker.value = false
})

// 切换表情选择器
const toggleEmojiPicker = () => {
  showEmojiPicker.value = !showEmojiPicker.value
}

// 插入表情
const insertEmoji = (emoji) => {
  const input = inputRef.value?.$el.querySelector('input')
  if (!input) return

  const start = input.selectionStart
  const end = input.selectionEnd

  text.value = text.value.slice(0, start) + emoji + text.value.slice(end)

  nextTick(() => {
    input.setSelectionRange(start + emoji.length, start + emoji.length)
    input.focus()
  })
  showEmojiPicker.value = false
}

// 发送文本消息
const send = () => {
  if (text.value.trim()) {
    emit('send', text.value.trim())
    text.value = ''
  }
}

// 文件上传处理
function handleSendFile(fileObj) {
  if (!fileObj?.raw) return

  const url = URL.createObjectURL(fileObj.raw)
  const token = getCookie('sands_ACCESS_TOKEN')

  const body = {
    toUsername: props.activeUser.username,
    fromUsername: userStore.userInfo.name,
    nickname: userStore.userInfo.nickname || userStore.userInfo.name,
    type: fileObj.raw.type.startsWith('image/') ? 'image' : 'file',
    name: fileObj.name,
    url,
  }

  console.log('发送文件:', body)

  // 发事件给父组件处理
  emit('send-file', body)
}

</script>

<style scoped>
.stardew-chat-input {
  display: flex;
  align-items: center;
  gap: 10px;
  padding: 12px;
  background-color: #e4f0d0;
  border-top: 3px solid #5a3921;
}

.stardew-button {
  position: relative;
  width: 44px;
  height: 44px;
  font-size: 20px;
  background-color: #7da666;
  color: white;
  border: 3px solid #5a3921;
  border-radius: 0;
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

.stardew-button:disabled {
  background-color: #ccc;
  cursor: not-allowed;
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

.stardew-send-btn {
  background-color: #d87c7c;
}

.stardew-input-box {
  flex: 1;
  
  :deep(.el-input__wrapper) {
    background-color: #f9f7e9;
    border: 3px solid #5a3921;
    border-radius: 0;
    box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
  }
  
  :deep(.el-input__inner) {
    color: #5a3921;
    font-family: 'Press Start 2P', cursive, sans-serif;
    font-size: 14px;
  }
}

.stardew-emoji-wrapper {
  position: relative;
}

.stardew-emoji-picker {
  position: absolute;
  top: -220px;
  left: 0;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  padding: 10px;
  box-shadow: 4px 4px 0 rgba(90, 57, 33, 0.2);
  z-index: 1000;
}

.stardew-emoji-list {
  display: grid;
  grid-template-columns: repeat(6, 1fr);
  gap: 8px;
  max-height: 200px;
  overflow-y: auto;
  width: 300px;
}

.stardew-emoji-item {
  font-size: 24px;
  background: transparent;
  border: none;
  cursor: pointer;
  transition: transform 0.1s;
}

.stardew-emoji-item:hover {
  transform: scale(1.2);
}

.stardew-emoji-item:active {
  transform: scale(0.9);
}
</style>
