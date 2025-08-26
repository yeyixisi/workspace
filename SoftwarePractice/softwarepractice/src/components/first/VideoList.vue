<template>
  <div class="stardew-video-list-container">
    <div class="stardew-video-list">
      <VideoCard 
        v-for="video in filteredVideos" 
        :key="video.id" 
        :video="video" 
        class="stardew-video-item"
      />
    </div>
  </div>
</template>

<script setup>
import VideoCard from '@/components/first/VideoCard.vue';  
import { ref, computed, defineProps } from 'vue';

const props = defineProps({
  searchQuery: String
});

const videos = ref([
  { id: 1, title: "农场生活指南", description: "学习如何在星露谷经营农场", views: 100000, thumbnail: new URL("@/assets/vue.svg", import.meta.url).href },
  { id: 2, title: "采矿技巧大全", description: "深入矿洞获取珍贵矿石", views: 50000, thumbnail: new URL("@/assets/vue.svg", import.meta.url).href },
  { id: 3, title: "钓鱼教程", description: "掌握各种鱼类的最佳钓法", views: 75000, thumbnail: new URL("@/assets/vue.svg", import.meta.url).href },
  { id: 4, title: "村民喜好指南", description: "了解每位村民的喜好礼物", views: 30000, thumbnail: new URL("@/assets/vue.svg", import.meta.url).href }
]);

const filteredVideos = computed(() => {
  if (!props.searchQuery) return videos.value;
  
  const query = props.searchQuery.toLowerCase();
  
  const scoredVideos = videos.value.map(video => {
    let score = 0;
    const title = video.title.toLowerCase();
    const description = video.description.toLowerCase();

    if (title.includes(query)) score += 30;
    else if (description.includes(query)) score += 15;

    const queryChars = Array.from(query);
    
    let consecutiveMatches = 0;
    queryChars.forEach((char, index) => {
      if (title.includes(char)) {
        score += 3;
        if (index > 0 && title.includes(queryChars[index - 1] + char)) {
          consecutiveMatches++;
        }
      }
      
      if (description.includes(char)) {
        score += 1;
      }
    });
    
    score += consecutiveMatches * 5;

    return { ...video, score };
  });

  const validVideos = scoredVideos.filter(video => video.score > 0);

  return validVideos
    .sort((a, b) => {
      if (b.score !== a.score) {
        return b.score - a.score;
      }
      return b.views - a.views;
    })
    .slice(0, 15);
});
</script>

<style scoped>
.stardew-video-list-container {
  padding: 20px;
  background-color: #e4f0d0;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40"><rect width="20" height="20" fill="%23d4e2b8"/><rect x="20" y="20" width="20" height="20" fill="%23d4e2b8"/></svg>');
}

.stardew-video-list {
  display: grid;
  grid-template-columns: repeat(auto-fill, minmax(320px, 1fr));
  gap: 20px;
  max-width: 1400px;
  margin: 0 auto;
}

.stardew-video-item {
  transition: transform 0.2s;
}

.stardew-video-item:hover {
  transform: translateY(-5px);
}


</style>