<template>
  <div class="home">
    <Carousel />
    
    <div class="search-container">
      <div class="pixel-input-container">
        <input 
          v-model="searchInputText" 
          @keyup.enter="handleClick" 
          class="pixel-input" 
          placeholder="搜索..."
        />
        <div class="pixel-input-shadow"></div>
      </div>
      <button class="pixel-button" @click="handleClick">
        搜索
        <span class="pixel-button-shadow"></span>
      </button>
    </div>
    
    <Video :search-query="searchText" />
  </div>
</template>

<script setup>
import Carousel from './first/Carousel.vue'
import Video from './first/VideoList.vue'
import { ref } from 'vue';

const searchText = ref('');
const searchInputText = ref('');

const handleClick = () => {
  searchText.value = searchInputText.value;
}
</script>

<style scoped>
.home {
  width: 100%;
  margin: 0 auto;
  text-align: center;
  background-color: #e4f0d0;
  padding: 20px;
  border: 4px solid #5a3921;
  border-radius: 0;
  position: relative;
  box-shadow: inset 0 0 10px rgba(0, 0, 0, 0.1);
  font-family: 'Press Start 2P', 'Courier New', monospace;
  min-height: 100vh;
}

.home::before {
  content: "";
  position: absolute;
  top: 0;
  left: 0;
  right: 0;
  bottom: 0;
  background-image: url('data:image/svg+xml;utf8,<svg xmlns="http://www.w3.org/2000/svg" width="40" height="40" viewBox="0 0 40 40"><rect width="20" height="20" fill="%23d4e2b8"/><rect x="20" y="20" width="20" height="20" fill="%23d4e2b8"/></svg>');
  opacity: 0.3;
  z-index: -1;
}

.search-container {
  display: flex;
  justify-content: center;
  gap: 15px;
  margin: 20px auto;
  width: 60%;
  max-width: 600px;
  position: relative;
  z-index: 2;
}

.pixel-input-container {
  position: relative;
  flex-grow: 1;
}

.pixel-input {
  width: 100%;
  padding: 12px 15px;
  border: 3px solid #5a3921;
  background-color: #f9f7e9;
  color: #5a3921;
  font-family: 'Press Start 2P', 'Courier New', monospace;
  font-size: 14px;
  outline: none;
  position: relative;
  z-index: 2;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
}

.pixel-input-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #8b5a2b;
  z-index: 1;
}

.pixel-input::placeholder {
  color: #a78d7d;
  font-size: 12px;
}

.pixel-button {
  position: relative;
  padding: 12px 24px;
  border: none;
  background-color: #7da666;
  color: #fff;
  font-family: 'Press Start 2P', 'Courier New', monospace;
  font-size: 12px;
  cursor: pointer;
  text-shadow: 1px 1px 0 rgba(0, 0, 0, 0.3);
  transition: all 0.1s ease;
  border: 3px solid #5a3921;
  box-shadow: 4px 4px 0 rgba(0, 0, 0, 0.2);
}

.pixel-button-shadow {
  position: absolute;
  top: 4px;
  left: 4px;
  right: -4px;
  bottom: -4px;
  background-color: #5a3921;
  z-index: -1;
}

.pixel-button:active {
  transform: translate(3px, 3px);
  box-shadow: 1px 1px 0 rgba(0, 0, 0, 0.2);
}

.pixel-button:hover {
  background-color: #8fbc8f;
}
</style>