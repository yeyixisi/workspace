import { createApp } from 'vue';
import App from './App.vue';
import ElementPlus from 'element-plus';
import 'element-plus/dist/index.css';
import router from './router/index.js';
import { createPinia } from 'pinia';

//import 'material-symbols';

import '@/assets/Style/pixel-font.css'



const app = createApp(App);

app.use(createPinia()); // 注册 Pinia
app.use(ElementPlus);   // 注册 Element Plus
app.use(router);        // 注册 Vue Router

app.mount('#app');
