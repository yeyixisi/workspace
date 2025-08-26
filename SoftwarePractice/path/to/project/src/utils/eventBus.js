import { reactive } from 'vue';

export function createEventBus() {
  const bus = reactive({});
  return {
    $on(event, callback) {
      if (!bus[event]) bus[event] = [];
      bus[event].push(callback);
    },
    $off(event, callback) {
      if (bus[event]) {
        bus[event] = bus[event].filter(cb => cb !== callback);
      }
    },
    $emit(event, ...args) {
      if (bus[event]) {
        bus[event].forEach(callback => callback(...args));
      }
    }
  };
}