<template>
  <div class="dashboard-container">
    <div class="clock-content">
      <div class="time">{{ timeStr }}</div>
      <div class="date">{{ dateStr }}</div>
    </div>
  </div>
</template>

<script setup lang="ts">
import { ref, onMounted, onUnmounted } from 'vue'

const timeStr = ref('')
const dateStr = ref('')
let timer: ReturnType<typeof setInterval> | null = null

const updateTime = () => {
  const now = new Date()
  
  // Format Time: HH:MM
  const hours = String(now.getHours()).padStart(2, '0')
  const minutes = String(now.getMinutes()).padStart(2, '0')
  timeStr.value = `${hours}:${minutes}`
  
  // Format Date: Weekday, Month Day
  // Using zh-CN for Chinese locale as per other UI elements
  const options: Intl.DateTimeFormatOptions = { 
    weekday: 'long', 
    month: 'long', 
    day: 'numeric' 
  }
  dateStr.value = now.toLocaleDateString('zh-CN', options)
}

onMounted(() => {
  updateTime()
  timer = setInterval(updateTime, 1000)
})

onUnmounted(() => {
  if (timer) clearInterval(timer)
})
</script>

<style scoped>
.dashboard-container {
  height: 100%;
  width: 100%;
  display: flex;
  align-items: center;
  justify-content: center;
  /* Use transparent background to blend with main content area or specific color */
  background: transparent; 
  overflow: hidden;
}

.clock-content {
  text-align: center;
  animation: fadeIn 1s ease-out;
  /* Center visually in the available space */
  margin-top: -10vh; 
}

.time {
  font-size: 160px; /* Very large */
  font-weight: 700;
  color: #1D1D1F;
  line-height: 1;
  letter-spacing: -4px;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Display", "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
  text-shadow: 0 4px 12px rgba(0,0,0,0.05);
}

.date {
  font-size: 28px;
  font-weight: 500;
  color: #86868B;
  margin-top: 16px;
  letter-spacing: 0.5px;
  font-family: -apple-system, BlinkMacSystemFont, "SF Pro Text", "Segoe UI", Roboto, Helvetica, Arial, sans-serif;
}

@keyframes fadeIn {
  from { opacity: 0; transform: translateY(20px); }
  to { opacity: 1; transform: translateY(0); }
}

/* Responsive adjustments */
@media (max-width: 768px) {
  .time {
    font-size: 80px;
  }
  .date {
    font-size: 20px;
  }
}
</style>
