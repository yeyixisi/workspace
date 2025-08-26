import { createApp } from 'vue';
import App from './App.vue';
import { createEventBus } from './utils/eventBus'; // 假设我们创建了一个工具函数来生成事件总线

// 创建全局事件总线
const eventBus = createEventBus();

const app = createApp(App);

// 将事件总线挂载到全局对象上
app.config.globalProperties.$eventBus = eventBus;

app.mount('#app');