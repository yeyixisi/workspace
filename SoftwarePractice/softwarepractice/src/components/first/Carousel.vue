<template>
  <div class="container">
    <!-- 左侧轮播图 -->
    <el-carousel class="left-carousel" trigger="hover">
      <el-carousel-item v-for="item in 4" :key="item">
        <img class="carousel-img" :src="`https://naive-ui.oss-cn-beijing.aliyuncs.com/carousel-img/carousel${item}.jpeg`" />
      </el-carousel-item>
    </el-carousel>

    <!-- 右侧时间显示 -->
    <div class="right-panel">
      <!-- 新增励志名言 -->
      
      <div class="time-section">
        <div class="current-day">{{ currentDay }}</div>
        <div class="current-weekday">{{ currentWeekday }}</div>
        <!--
        <div class="countdown">
          <p>距管理员生日还剩 {{ daysToBirthday }} 天</p>
          
          <p>距CSP-J/S2025第二轮还剩 {{ daysToCSP }} 天</p>
          
        </div>
        -->
      </div>
      <div class="motivational-quote">{{ selectedQuote }}</div>
    </div>
  </div>
</template>

<script>
export default {
  data() {
    return {
      currentDay: '',
      currentWeekday: '',
      // 定义目标日期（请根据实际情况修改）
      targetDates: {
        birthday: new Date(new Date().getFullYear(), 6, 8), // 7月8日（月份从0开始）
        csp: new Date(2025, 9, 25) // 假设CSP第二轮在2025年10月25日
      },
      // 包含10条精选名言的数组
      motivationalQuotes: [
        "积硅步以至千里，积小流以成江海——荀子",
        "博观而约取，厚积而薄发——苏轼",
        "日拱一卒无有尽，功不唐捐终入海",
        "看似寻常最奇崛，成如容易却艰辛——王安石",
        "路虽远行则将至，事虽难做则必成",
        "追风赶月莫停留，平芜尽处是春山",
        "长风破浪会有时，直挂云帆济沧海——李白",
        "千淘万漉虽辛苦，吹尽狂沙始到金——刘禹锡",
        "古之立大事者，不惟有超世之才，亦必有坚忍不拔之志——苏轼",
        "代码是对逻辑的极致追求，算法是智慧的璀璨结晶"
      ],
      selectedQuote: "" // 存储随机选中的名言

    }
  },
  computed: {
    daysToBirthday() {
      if(this.targetDates.birthday < new Date()) this.targetDates.birthday.setFullYear(this.targetDates.birthday.getFullYear() + 1) ;
      return this.calculateDaysDiff(this.targetDates.birthday)
    },
    daysToCSP() {
      return this.calculateDaysDiff(this.targetDates.csp)
    }
  },
  mounted() {
    this.updateTime()
    setInterval(this.updateTime, 1000)
    // 每天检查日期变更
    setInterval(this.adjustTargetDates, 1000 * 60 * 60)
  
    this.selectRandomQuote();
  },
  methods: {
    updateTime() {
      const option1 = { month: 'numeric', day: 'numeric', year: 'numeric' }
      const option2 = { weekday: 'long' }
      this.currentDay = new Date().toLocaleDateString('zh-CN', option1)
      this.currentWeekday = new Date().toLocaleDateString('zh-CN', option2)
    },
    // 计算天数差
    calculateDaysDiff(targetDate) {
      const now = new Date()
      const diff = targetDate - now
      return Math.max(Math.ceil(diff / (1000 * 60 * 60 * 24)), 0)
    },
    // 调整跨年日期
    adjustTargetDates() {
      const now = new Date()
      // 如果生日已过，设置为下一年
      if (now > this.targetDates.birthday) {
        this.targetDates.birthday.setFullYear(now.getFullYear() + 1)
      }
    },

    // 随机选择名言
    selectRandomQuote() {
      const randomIndex = Math.floor(Math.random() * this.motivationalQuotes.length);
      this.selectedQuote = this.motivationalQuotes[randomIndex];
      //this.selectedQuote = this.motivationalQuotes[8];
    }
  }
}
</script>

<style scoped>/* 整体容器 */
.container {
  display: flex;
  height: 256px;
  padding: 10px;
  overflow: hidden;
  background: linear-gradient(
    135deg,
    rgba(245, 245, 245, 0.9) 0%,
    rgba(240, 240, 240, 0.9) 100%
  );
  border-radius: 12px;
  box-shadow: 0 4px 6px rgba(0, 0, 0, 0.1);
}

/* 左侧轮播图背景 */
.left-carousel {
  flex: 1;
  max-width: 50%;
  margin-right: 20px;
  border-radius: 8px;
  padding: 15px;
}
.carousel-img {
  width: 100%;
  height: 80%;
  object-fit: cover;
  border-radius: 8px;
}

.right-panel {
  flex: 1;
  padding: 20px;
  border-radius: 10px;
  background-color: #E0F2F1; /* 柔和浅灰背景 */
  box-shadow: 0 2px 8px rgba(0, 0, 0, 0.08);
  border: 1px solid #e0e3e7;
  color: #2c3e50; /* 深蓝灰字体，沉稳干练 */
}



.time-section {
  padding: 20px;
  border-radius: 8px;
  margin-bottom: 20px;
}

.current-day {
  font-size: 30px;
  color: #2c3e50;
  margin-bottom: 15px;
}

.current-weekday {
  font-size: 27px;
  color: #2c3e50;
  margin-bottom: 15px;
}

.contest-info {
  background: white;
  padding: 20px;
  border-radius: 8px;
}

.contest-info h2 {
  color: #2c3e50;
  margin-bottom: 15px;
}

.contest-info p {
  margin: 8px 0;
  color: #34495e;
}

.notice {
  color: #e74c3c;
  margin-top: 15px;
  font-size: 0.9em;
}

.countdown p {
  font-size: 22px;
  color: #a113bd;
  margin: 8px 0;
  letter-spacing: 0.05em; /* 新增字间间距 */
  text-rendering: optimizeLegibility; /* 优化文字渲染 */
}

/* 新增名言样式 */
.motivational-quote {
  margin-top: 12px;
  font-size: 25px; /* 增大字号 */
  color: #2d4059; /* 深蓝灰色 */
  font-style: italic;
  text-align: center;
  padding: 8px 15px;
  border-radius: 4px;
  /* 新增艺术效果 */
  font-family: '华文楷体', 'KaiTi', serif; /* 优先使用楷体 */
  text-shadow: 1px 1px 2px rgba(45, 64, 89, 0.2); /* 文字阴影 */
  position: relative;
}
</style>