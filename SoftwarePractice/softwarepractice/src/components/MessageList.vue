<template>
    <div class="message-list">
      <h2>消息列表</h2>
  
      <el-table :data="messages" style="width: 100%">
        <el-table-column prop="title" label="标题" width="200" />
        <el-table-column prop="summary" label="内容摘要" />
        <el-table-column prop="time" label="时间" width="180" />
        <el-table-column label="操作" width="180">
          <template #default="scope">
            <el-button size="small" @click="viewMessage(scope.row)">查看</el-button>
            <el-button type="danger" size="small" @click="deleteMessage(scope.$index)">删除</el-button>
          </template>
        </el-table-column>
      </el-table>
  
      <el-empty v-if="messages.length === 0" description="暂无消息" />
    </div>
  </template>
  
  <script setup>
  import { ref } from 'vue'
  import { ElMessageBox, ElMessage } from 'element-plus'
  
  const messages = ref([
    {
      title: '系统维护通知',
      summary: '平台将于 4 月 25 日凌晨进行维护，请提前保存数据。',
      time: '2025-04-22 09:30',
      content: '为了提供更稳定的服务，平台将在 4 月 25 日 0:00 至 4:00 期间进行系统维护，期间部分功能可能暂不可用。'
    },
    {
      title: '课程作业提醒',
      summary: '《Vue.js 基础》作业将在本周五截止，请尽快提交。',
      time: '2025-04-21 14:20',
      content: '亲爱的学生，《Vue.js 基础》课程的“组件通信练习”作业将在 4 月 26 日 23:59 截止，请及时完成提交。'
    }
  ])
  
  const viewMessage = (message) => {
    ElMessageBox.alert(message.content, message.title, {
      confirmButtonText: '知道了',
      type: 'info'
    })
  }
  
  const deleteMessage = (index) => {
    ElMessageBox.confirm('确定要删除这条消息吗？', '提示', {
      confirmButtonText: '删除',
      cancelButtonText: '取消',
      type: 'warning'
    }).then(() => {
      messages.value.splice(index, 1)
      ElMessage.success('消息已删除')
    })
  }
  </script>
  
  <style scoped>
  .message-list {
    padding: 20px;
  }
  </style>
  