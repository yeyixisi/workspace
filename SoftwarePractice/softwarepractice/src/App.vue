<script setup>
import { onMounted, onBeforeUnmount } from 'vue'
import { wsClient } from '@/Utils/webSocketUtil'
import { useUserStore } from '@/stores/user'





onMounted(() => {
  wsClient.connect(() => {
    // 好友请求订阅
    wsClient.subscribe('/user/queue/requestFriend', (message) => {
      console.log('收到好友请求:', message);
      // 通知组件刷新好友请求列表
      window.dispatchEvent(new CustomEvent('new-friend-request', { detail: message }));
    });


    // 聊天消息订阅
    wsClient.subscribe('/user/queue/chat', (message) => {
      console.log('收到聊天消息:', message);
      // 全局派发事件
      window.dispatchEvent(new CustomEvent('new-chat-message', { detail: message }));
    });
  });
});



onBeforeUnmount(() => {
  wsClient.disconnect()
})
</script>

<template>
  <router-view></router-view>
  <!--
  <li v-for="(x,y,z) in obj" :key='y'>{{ x }}++{{ y }}++{{ z }}</li>
  <li v-for="(x,y,z) in items" :key='y'>{{ x }}++{{ y }}++{{ z }}</li>
  key是唯一索引值
  循环渲染
  -->
  <!--scoped 可以阻挡样式向下继承-->
</template>

<style>

* {
  margin: 0;
  padding: 0;
  box-sizing: border-box;
}

html, body {
  height: 100%;
  background-color: white;
}

#app {
  width: 100%;
  height: 100%;
  display: flex; /* 添加flex布局 */
  flex-direction: column; /* 垂直排列 */
}

/* 确保router-view可以滚动 */
.router-view-container {
  flex: 1;
  overflow-y: auto;
  position: relative;
}


.stardew-input, .stardew-select {
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 15px;
  padding: 8px;
  border: 2px solid #5a3921;
  border-radius: 4px;
  background-color: #f9f7e9;
  color: #5a3921;
}

.stardew-input:focus, .stardew-select:focus {
  outline: none;
  border-color: #7da666;
  box-shadow: 0 0 0 2px rgba(125, 166, 102, 0.3);
}

</style>