<template>
  <button 
    class="stardew-feature-btn"
    @click="$emit('action')"
  >
    <span class="feature-icon">{{ feature.icon }}</span>
    <span class="feature-name">{{ feature.name }}</span>
  </button>
</template>

<script setup>
defineProps({
  feature: Object
});

defineEmits(['action']);
</script>

<style scoped>
.stardew-feature-btn {
  padding: 10px;
  background-color: #e4f0d0;
  border: 3px solid #5a3921;
  display: flex;
  flex-direction: column;
  align-items: center;
  cursor: pointer;
  transition: all 0.1s;
}

.stardew-feature-btn:hover {
  background-color: #7da666;
  color: white;
  transform: translateY(-3px);
}

.feature-icon {
  font-size: 24px;
  margin-bottom: 5px;
}

.feature-name {
  font-size: 10px;
}
</style>