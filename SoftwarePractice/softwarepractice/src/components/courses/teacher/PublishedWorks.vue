<template>
  <div class="pixel-published-works">
    <h1 class="pixel-title">已发布的作业</h1>

    <!-- 作业表格 -->
    <div class="pixel-work-table">
      <div class="pixel-table-header">
        <div class="pixel-table-cell" style="width: 180px;">课程名称</div>
        <div class="pixel-table-cell" style="width: 180px;">作业标题</div>
        <div class="pixel-table-cell">截止时间</div>
        <div class="pixel-table-cell">状态</div>
        <div class="pixel-table-cell" style="width: 240px;">操作</div>
      </div>
      
      <div class="pixel-table-body">
        <div v-for="(work, index) in filteredWorks" :key="index" class="pixel-table-row">
          <div class="pixel-table-cell" style="width: 180px;">{{ work.courseName }}</div>
          <div class="pixel-table-cell" style="width: 180px;">{{ work.title }}</div>
          <div class="pixel-table-cell">{{ work.deadline }}</div>
          <div class="pixel-table-cell">
            <span class="pixel-tag" :class="work.status === '全部提交' ? 'pixel-success' : 'pixel-warning'">
              {{ work.status }}
            </span>
          </div>
          <div class="pixel-table-cell" style="width: 240px;">
            <button class="pixel-button pixel-small" @click="viewDetail(work)">
              <span class="button-text">详情</span>
              <span class="button-shadow"></span>
            </button>
            <button class="pixel-button pixel-small pixel-primary" @click="editWork(work)">
              <span class="button-text">修改</span>
              <span class="button-shadow"></span>
            </button>
            <button class="pixel-button pixel-small pixel-danger" @click="deleteWork(index)">
              <span class="button-text">删除</span>
              <span class="button-shadow"></span>
            </button>
          </div>
        </div>
      </div>
    </div>
  </div>
</template>

<script setup>
import { ref, computed, onMounted } from 'vue'
import { useRouter } from 'vue-router'
import { useUserStore } from '@/stores/user'
import { fetchMyWorks } from '@/stores/work'

const userStore = useUserStore()
const router = useRouter()
const searchQuery = ref('')
const workList = ref([])

onMounted(() => {
  const teacherName = userStore.userInfo.name
  fetchMyWorks(teacherName).then(data => {
    workList.value = data
  })
})

const filteredWorks = computed(() => {
  return workList.value.filter(work =>
    work.title.includes(searchQuery.value))
})


const viewDetail = (work) => {
  console.log('查看详情：', work)
}

const editWork = (work) => {
  console.log('修改作业：', work)
}

const deleteWork = (index) => {
  workList.value.splice(index, 1)
}
</script>

<style scoped>
.pixel-published-works {
  padding: 20px;
  background-color: #e4f0d0;
  font-family: 'Press Start 2P', cursive, sans-serif;
  color: #5a3921;
}

.pixel-title {
  color: #5a3921;
  text-shadow: 3px 3px 0 #8fbc8f;
  margin-bottom: 30px;
  font-size: 24px;
  text-align: center;
}

.pixel-button {
  position: relative;
  padding: 8px 16px;
  border: none;
  background-color: #8fbc8f;
  color: white;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 12px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
  transition: all 0.1s ease;
  margin-bottom: 20px;
}

.pixel-primary {
  background-color: #7da666;
}

.pixel-danger {
  background-color: #e47a7a;
}

.pixel-small {
  padding: 4px 8px;
  font-size: 10px;
}

.pixel-button:hover {
  background-color: #9ccc65;
}

.pixel-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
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

.button-text {
  position: relative;
  z-index: 1;
}

.pixel-work-table {
  border: 4px solid #5a3921;
  box-shadow: 8px 8px 0 rgba(0, 0, 0, 0.2);
  background-color: #f5f5f5;
  margin-top: 20px;
}

.pixel-table-header {
  display: flex;
  background-color: #5a3921;
  color: white;
  font-size: 12px;
}

.pixel-table-cell {
  padding: 12px 8px;
  text-align: left;
}

.pixel-table-body {
  max-height: 500px;
  overflow-y: auto;
}

.pixel-table-row {
  display: flex;
  border-bottom: 2px solid #5a3921;
}

.pixel-table-row:last-child {
  border-bottom: none;
}

.pixel-table-row:hover {
  background-color: #e4f0d0;
}

.pixel-tag {
  font-size: 10px;
  padding: 4px 8px;
  border-radius: 0;
  color: white;
  border: 2px solid #5a3921;
  box-shadow: 2px 2px 0 rgba(0, 0, 0, 0.2);
}

.pixel-success {
  background-color: #7da666;
}

.pixel-warning {
  background-color: #e6a23c;
}

.pixel-table-actions {
  display: flex;
  gap: 8px;
}


</style>