<template>
  <div class="stardew-video-card">
    <div class="stardew-video-thumbnail">
      <img :src="video.thumbnail" alt="video thumbnail" class="stardew-thumbnail-img" />
      <div class="stardew-play-button" @click="onPlayClick">▶</div>
    </div>
    
    <div class="stardew-video-info">
      <h3 class="stardew-video-title">{{ video.title }}</h3>
      <p class="stardew-video-description">{{ video.description }}</p>
      
      <div class="stardew-video-footer">
        <span class="stardew-video-views">{{ video.views }} views</span>
        <button class="stardew-button" @click="onPlayClick">
          Play
          <span class="button-shadow"></span>
        </button>
      </div>
    </div>
  </div>
</template>

<script setup>
import { useRouter } from 'vue-router'
const props = defineProps({
  video: {
    type: Object,
    required: true,
  },
});

const router = useRouter()
const onPlayClick = () => {
  // 跳转到视频播放页，使用视频的id作为courseId参数
  router.push({ name: 'VideoPlayer', params: { courseId: props.video.id } })
}
</script>

<style scoped>
.stardew-video-card {
  width: 320px;
  background-color: #f9f7e9;
  border: 3px solid #5a3921;
  box-shadow: 6px 6px 0 rgba(90, 57, 33, 0.2);
  font-family: 'Press Start 2P', cursive, sans-serif;
  overflow: hidden;
}

.stardew-video-thumbnail {
  position: relative;
  width: 100%;
  height: 180px;
  background-color: #d4e2b8;
}

.stardew-thumbnail-img {
  width: 100%;
  height: 100%;
  object-fit: cover;
  image-rendering: pixelated;
}

.stardew-play-button {
  position: absolute;
  top: 50%;
  left: 50%;
  transform: translate(-50%, -50%);
  width: 50px;
  height: 50px;
  background-color: rgba(125, 166, 102, 0.8);
  border: 3px solid #5a3921;
  border-radius: 50%;
  display: flex;
  align-items: center;
  justify-content: center;
  color: white;
  font-size: 24px;
  cursor: pointer;
  transition: all 0.2s;
}

.stardew-play-button:hover {
  background-color: rgba(125, 166, 102, 1);
  transform: translate(-50%, -50%) scale(1.1);
}

.stardew-video-info {
  padding: 15px;
}

.stardew-video-title {
  font-size: 20px;
  color: #5a3921;
  margin-bottom: 10px;
  line-height: 1.4;
}

.stardew-video-description {
  font-size: 15px;
  color: #8b5a2b;
  margin-bottom: 15px;
  line-height: 1.4;
}

.stardew-video-footer {
  display: flex;
  justify-content: space-between;
  align-items: center;
}

.stardew-video-views {
  font-size: 12px;
  color: #8b5a2b;
}

.stardew-button {
  position: relative;
  padding: 6px 12px;
  background-color: #7da666;
  color: white;
  border: 3px solid #5a3921;
  font-family: 'Press Start 2P', cursive, sans-serif;
  font-size: 10px;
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

.button-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: -1;
}
</style>