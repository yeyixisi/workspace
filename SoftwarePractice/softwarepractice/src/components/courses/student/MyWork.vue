<template>
  <div class="stardew-work">
    <div class="stardew-header">
      <h1 class="pixel-font">我的作业</h1>
      <div class="wooden-divider"></div>
    </div>
    
    <div class="stardew-table">
      <div class="table-header pixel-font">
        <div class="header-cell" style="width: 22%;">课程名称</div>
        <div class="header-cell" style="width: 22%;">作业标题</div>
        <div class="header-cell" style="width: 18%;">截止时间</div>
        <div class="header-cell" style="width: 14%;">状态</div>
        <div class="header-cell" style="width: 24%;">操作</div>
      </div>
      
      <div class="table-body">
        <div 
          v-for="(work, index) in workList" 
          :key="index" 
          class="table-row pixel-font"
          :class="{'row-even': index % 2 === 0, 'row-odd': index % 2 !== 0}"
        >
          <div class="body-cell" style="width: 22%;">{{ work.courseName }}</div>
          <div class="body-cell" style="width: 22%;">{{ work.title }}</div>
          <div class="body-cell" style="width: 18%;">{{ work.deadline }}</div>
          <div class="body-cell" style="width: 14%;">
            <span 
              class="status-tag"
              :class="{'completed': work.status === '已完成', 'pending': work.status === '未完成'}"
            >
              {{ work.status }}
            </span>
          </div>
          <div class="body-cell button-group" style="width: 24%;">
            <button class="stardew-button view-btn" @click="handleView(work)">查看</button>
            <button 
              class="stardew-button submit-btn" 
              @click="handleSubmit(work)"
              :disabled="work.status === '已完成'"
            >
              {{ work.status === '已完成' ? '已提交' : '提交' }}
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref } from 'vue';
import { useRouter } from 'vue-router';

const router = useRouter();

const workList = ref([
  { courseName: 'Vue.js 基础', title: '组件通信练习', deadline: '2023-12-31', status: '已完成' },
  { courseName: 'React 原理', title: 'Hooks 实践', deadline: '2024-01-15', status: '未完成' },
  { courseName: 'Node.js 实战', title: 'Express 项目', deadline: '2024-02-01', status: '未完成' }
]);

const handleView = (work) => {
  router.push({
    name: 'WorkView',
    params: { id: encodeURIComponent(work.title) },
    query: {
      courseName: work.courseName,
      deadline: work.deadline,
      status: work.status
    }
  });
};

const handleSubmit = (work) => {
  if (work.status === '未完成') {
    work.status = '已完成';
    // 这里可以添加实际提交逻辑
    console.log(`已提交作业: ${work.title}`);
  }
};
</script>

<style scoped>


.stardew-work {
  padding: 20px;
  background-color: #f5e6c8;
  min-height: 100vh;
}

.pixel-font {
  font-family: 'Press Start 2P', cursive;
  font-size: 14px;
  color: #4a3c2a;
}

.stardew-header {
  text-align: center;
  margin-bottom: 30px;
}

.stardew-header h1 {
  font-size: 24px;
  color: #5e3a1e;
  text-shadow: 3px 3px 0 #e8c89e;
  margin-bottom: 15px;
}

.wooden-divider {
  height: 16px;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="100" height="16" viewBox="0 0 100 16"><rect fill="%235e3a1e" width="100" height="8"/><rect fill="%23a67c52" y="8" width="100" height="8"/></svg>');
  background-size: 100px 16px;
  margin: 0 auto;
  max-width: 600px;
}

.stardew-table {
  border: 4px solid #5e3a1e;
  border-radius: 0;
  background-color: #e8c89e;
  max-width: 1000px;
  margin: 0 auto;
  box-shadow: 8px 8px 0 rgba(0,0,0,0.2);
}

.table-header {
  display: flex;
  background-color: #a67c52;
  padding: 10px 0;
  border-bottom: 3px solid #5e3a1e;
}

.header-cell {
  padding: 0 10px;
  text-align: center;
  color: #fff;
  text-shadow: 2px 2px 0 #5e3a1e;
}

.table-body {
  padding: 5px 0;
}

.table-row {
  display: flex;
  padding: 10px 0;
  border-bottom: 2px solid #d4b483;
}

.row-even {
  background-color: #f0d9b5;
}

.row-odd {
  background-color: #e8c89e;
}

.body-cell {
  padding: 0 10px;
  text-align: center;
  display: flex;
  align-items: center;
  justify-content: center;
}

.button-group {
  display: flex;
  gap: 8px;
  justify-content: center;
}

.status-tag {
  padding: 4px 8px;
  border-radius: 0;
  font-size: 12px;
}

.completed {
  background-color: #8cc269;
  color: #2d4a14;
  border: 2px solid #2d4a14;
  box-shadow: 3px 3px 0 #2d4a14;
}

.pending {
  background-color: #e8a647;
  color: #5e3a1e;
  border: 2px solid #5e3a1e;
  box-shadow: 3px 3px 0 #5e3a1e;
}

.stardew-button {
  border: 2px solid;
  padding: 6px 8px;
  font-family: 'Press Start 2P', cursive;
  font-size: 12px;
  cursor: pointer;
  box-shadow: 3px 3px 0;
  transition: all 0.1s;
  min-width: 70px;
}

.view-btn {
  background-color: #6a9bd8;
  border-color: #2d4a7a;
  color: #2d4a14;
  box-shadow: 3px 3px 0 #2d4a7a;
}

.view-btn:hover {
  background-color: #5c8bc5;
  transform: translate(1px, 1px);
  box-shadow: 2px 2px 0 #2d4a7a;
}

.view-btn:active {
  transform: translate(3px, 3px);
  box-shadow: none;
}

.submit-btn {
  background-color: #8cc269;
  border-color: #2d4a14;
  color: #2d4a14;
  box-shadow: 3px 3px 0 #2d4a14;
}

.submit-btn:hover:not(:disabled) {
  background-color: #7db35a;
  transform: translate(1px, 1px);
  box-shadow: 2px 2px 0 #2d4a14;
}

.submit-btn:active:not(:disabled) {
  transform: translate(3px, 3px);
  box-shadow: none;
}

.submit-btn:disabled {
  background-color: #cccccc;
  border-color: #666666;
  color: #666666;
  box-shadow: 3px 3px 0 #666666;
  cursor: not-allowed;
  opacity: 0.7;
}
</style>