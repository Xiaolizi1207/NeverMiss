<template>
  <view v-if="visible" class="smart-toast-wrapper" :class="[typeClass, { 'slide-out': isLeaving }]">
    <view class="smart-toast-content glass-effect">
      <view class="icon-circle" :class="iconBgClass">
        <MyIcon :name="iconName" :size="16" :color="iconColor" />
      </view>
      <text class="toast-text">{{ title }}</text>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, computed } from 'vue';
import MyIcon from '../Icon/Icon.vue'; 

const visible = ref(false);
const isLeaving = ref(false);
const title = ref('');
const type = ref('success'); // 'success' | 'info' | 'warning'
let timer: any = null;

// 暴露出 show 方法供父组件调用
const show = (options: { title: string; type?: 'success' | 'info' | 'warning'; duration?: number }) => {
  if (timer) clearTimeout(timer);
  
  title.value = options.title;
  type.value = options.type || 'success';
  visible.value = true;
  isLeaving.value = false;

  timer = setTimeout(() => {
    isLeaving.value = true; // 触发离场动画
    setTimeout(() => { visible.value = false; }, 300); // 动画结束后真正隐藏
  }, options.duration || 2000);
};

defineExpose({ show });

// 动态样式计算
const typeClass = computed(() => `toast-${type.value}`);
const iconBgClass = computed(() => `bg-${type.value}-light`);
const iconName = computed(() => {
  if (type.value === 'success') return 'check'; 
  if (type.value === 'warning') return 'alert';
  return 'info'; 
});
const iconColor = computed(() => {
  if (type.value === 'success') return '#16a34a'; // green
  if (type.value === 'warning') return '#ea580c'; // orange
  return '#2563eb'; // blue
});
</script>

<style scoped>
.smart-toast-wrapper {
  position: fixed; top: 10%; left: 0; right: 0;
  display: flex; justify-content: center; z-index: 9999;
  animation: slideDown 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}
.slide-out { animation: slideUp 0.3s cubic-bezier(0.34, 1.56, 0.64, 1) forwards; }

.smart-toast-content {
  display: flex; align-items: center; gap: 10px;
  padding: 8px 16px 8px 8px; border-radius: 40px;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1);
}
.glass-effect {
  background: rgba(255, 255, 255, 0.85); backdrop-filter: blur(10px); border: 1px solid rgba(255,255,255,0.5);
}
.icon-circle { width: 28px; height: 28px; border-radius: 50%; display: flex; align-items: center; justify-content: center; }
.bg-success-light { background: #dcfce7; }
.bg-info-light { background: #dbeafe; }
.bg-warning-light { background: #ffedd5; }
.toast-text { font-size: 14px; font-weight: 600; color: #111827; }

@keyframes slideDown { from { opacity: 0; transform: translateY(-20px) scale(0.9); } to { opacity: 1; transform: translateY(0) scale(1); } }
@keyframes slideUp { from { opacity: 1; transform: translateY(0) scale(1); } to { opacity: 0; transform: translateY(-20px) scale(0.9); } }
</style>