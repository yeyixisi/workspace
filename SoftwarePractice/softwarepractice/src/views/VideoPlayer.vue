<template>
  <div class="page">
    <div class="main">
      <div class="player-wrap">
        <video v-if="currentUrl" :src="currentUrl" controls autoplay preload="metadata"></video>
        <div v-else class="empty">暂无可播放视频</div>
      </div>
      <div class="suggest">
        <h3>推荐</h3>
        <div class="sug-grid">
          <div v-for="(s, i) in suggestions" :key="i" class="sug-item" @click="switchTo(i)">
            <img :src="s.thumb" alt="thumb" />
            <div class="sug-title">{{ s.title }}</div>
          </div>
        </div>
      </div>
    </div>

    <aside class="sidebar">
      <div class="tabs">
        <button :class="{active: tab==='intro'}" @click="tab='intro'">简介</button>
        <button :class="{active: tab==='comments'}" @click="tab='comments'">评论 <span class="badge">{{ comments.length }}</span></button>
      </div>

      <div v-if="tab==='intro'" class="intro">
        <div class="intro-row"><span class="label">课程ID</span><span>{{ courseId }}</span></div>
        <div class="intro-row"><span class="label">视频数量</span><span>{{ videoUrls.length }}</span></div>
        <div class="intro-row"><span class="label">当前索引</span><span>{{ currentIndex + 1 }}</span></div>
        <p class="intro-desc">支持边看边播，右侧可留言评论。若无法播放，请确认已登录且有课程权限。</p>
      </div>

      <div v-else class="comments">
        <div class="editor">
          <textarea v-model="draft" placeholder="与其赞同别人的话语，不如自己畅所欲言。" />
          <button class="publish" :disabled="!canPublish" @click="publish">发布</button>
        </div>
        <div class="list" v-if="comments.length">
          <div v-for="(c, i) in comments" :key="i" class="comment">
            <div class="meta">
              <span class="user">{{ c.user }}</span>
              <span class="time">{{ c.time }}</span>
            </div>
            <div class="content">{{ c.text }}</div>
          </div>
        </div>
        <div v-else class="no-comments">没有更多评论</div>
      </div>
    </aside>
  </div>
</template>

<script setup>
import { onMounted, ref, computed } from 'vue'
import { useRoute } from 'vue-router'
import { listCourseVideos } from '@/axios/requestVideo'

const route = useRoute()
const courseId = Number(route.params.courseId)

const loading = ref(true)
const videoUrls = ref([])
const currentIndex = ref(0)
const currentUrl = ref("")

const suggestions = ref([
  { title: '相关视频一', thumb: new URL('@/assets/vue.svg', import.meta.url).href },
  { title: '相关视频二', thumb: new URL('@/assets/vue.svg', import.meta.url).href },
  { title: '相关视频三', thumb: new URL('@/assets/vue.svg', import.meta.url).href }
])

const tab = ref('intro')
const draft = ref('')
const comments = ref([])
const canPublish = computed(() => draft.value.trim().length > 0)

function switchTo(i){
  if(videoUrls.value[i]){
    currentIndex.value = i
    currentUrl.value = videoUrls.value[i]
  }
}

function publish(){
  comments.value.unshift({
    user: '我',
    time: new Date().toLocaleString(),
    text: draft.value.trim()
  })
  draft.value = ''
}

onMounted(async () => {
  try {
    const { data } = await listCourseVideos(courseId)
    if (data && data.code === 200) {
      videoUrls.value = data.data || []
      currentUrl.value = videoUrls.value[0] || ''
      currentIndex.value = 0
    }
  } finally {
    loading.value = false
  }
})
</script>

<style scoped>
.page { display: grid; grid-template-columns: 1fr 360px; gap: 16px; padding: 12px; background: #0f0f0f; color: #eaeaea; min-height: calc(100vh - 48px); }
.main { display: flex; flex-direction: column; gap: 16px; }
.player-wrap { background: #000; width: 100%; aspect-ratio: 16/9; display:flex; align-items:center; justify-content:center; }
.player-wrap video { width: 100%; height: 100%; }
.empty { color: #888; padding: 24px; }

.suggest h3 { margin: 0 0 8px; font-size: 14px; color: #bbb; }
.sug-grid { display: grid; grid-template-columns: repeat(auto-fill, minmax(180px, 1fr)); gap: 10px; }
.sug-item { background: #1a1a1a; border-radius: 8px; overflow: hidden; cursor: pointer; border: 1px solid #2a2a2a; }
.sug-item img { display: block; width: 100%; height: 100px; object-fit: cover; }
.sug-title { padding: 8px; font-size: 13px; color: #ddd; white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.sidebar { background: #141414; border-left: 1px solid #2a2a2a; padding: 12px; }
.tabs { display:flex; gap: 8px; margin-bottom: 12px; }
.tabs button { background:#1f1f1f; border:1px solid #2a2a2a; color:#bbb; padding:6px 10px; border-radius:6px; cursor:pointer; }
.tabs button.active { background:#2a2a2a; color:#fff; border-color:#3a3a3a; }
.badge { background:#d84e4e; color:#fff; border-radius:10px; padding:0 6px; margin-left:6px; font-size:12px; }

.intro .intro-row { display:flex; justify-content:space-between; padding:6px 0; border-bottom:1px dashed #2a2a2a; }
.intro .label { color:#888; }
.intro-desc { color:#9a9a9a; font-size: 13px; padding-top:10px; }

.comments .editor { display:flex; gap:8px; margin-bottom:12px; }
.comments textarea { flex:1; min-height:72px; background:#1a1a1a; border:1px solid #2a2a2a; color:#ddd; border-radius:6px; padding:8px; resize:vertical; }
.publish { background:#ff5c5c; border:none; color:#fff; border-radius:6px; padding:0 16px; cursor:pointer; height:36px; align-self:flex-end; }
.publish:disabled { background:#555; cursor:not-allowed; }
.list .comment { padding:10px 0; border-bottom:1px solid #1f1f1f; }
.meta { color:#888; font-size:12px; display:flex; gap:8px; }
.content { color:#ddd; margin-top:6px; line-height:1.5; }
.no-comments { color:#666; text-align:center; padding:12px; }
</style>
