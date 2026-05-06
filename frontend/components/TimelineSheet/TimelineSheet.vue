<template>
  <view
    class="timeline-overlay"
    :class="{ 'is-visible': isDeadlineModalVisible }"
    @click="handleOverlayClose"
    @touchmove.stop.prevent="blockTouchMove"
  ></view>
    
  <view 
    class="timeline-sheet" 
    :class="[
      { 'is-visible': isDeadlineModalVisible },
      isFullScreen ? 'sheet-full' : 'sheet-half'
    ]"
  >
    <view class="drag-handle-area" @click="toggleFullScreen" @touchmove.stop.prevent="blockTouchMove">
      <view class="drag-indicator"></view>
    </view>

    <view class="sheet-header" @touchmove.stop.prevent="blockTouchMove">
      <view class="header-left">
        <text class="date-title">{{ selectedDateDisplay }}</text>
        <text class="date-subtitle">今天共有 {{ selectedDateTasks.length }} 项行程</text>
      </view>
      <view class="sync-btn" @click="syncToSystemCalendar">
        <MyIcon name="RefreshCw" color="#3b82f6" :size="14" />
        <text>同步日历</text>
      </view>
    </view>

    <view
      class="timeline-scroll-window"
      @touchstart="handleContentTouchStart"
      @touchmove="handleWindowTouchMove"
      @touchend="handleContentTouchEnd"
    >
      <scroll-view
        :scroll-y="isFullScreen"
        class="timeline-scroll-area"
        @scroll="handleScroll"
        @scrolltoupper="handleScrollToUpper"
      >
        <view v-if="selectedDateTasks.length === 0" class="empty-state-timeline">
          <MyIcon name="Sparkles" color="#9ca3af" :size="48" />
          <text class="empty-state-text">太棒了，这天没有待办任务</text>
        </view>

        <view v-else class="timeline-container">
          <view class="timeline-pillar"></view>

          <view v-for="(task, idx) in selectedDateTasks" :key="idx" class="timeline-node" :class="{ 'node-muted': task.statusTone === 'expired' }">
            <view class="time-block" :class="{ 'time-block-muted': task.statusTone === 'expired' }">
              <text class="time-main">{{ task.time || '10:00' }}</text>
              <text class="time-duration">{{ task.timeHint || task.duration || 'Planned' }}</text>
            </view>
            
            <view class="node-dot" :class="[task.statusTone === 'expired' ? 'bg-muted' : 'bg-' + task.priority]"></view>

            <view class="time-card" :class="{ 'time-card-muted': task.statusTone === 'expired' }">
              <view class="card-border-left" :class="task.statusTone === 'expired' ? 'priority-muted' : 'priority-' + task.priority"></view>
              <view class="card-inner">
                <view class="card-top-row">
                  <text class="task-name">{{ task.title }}</text>
                  <text v-if="task.status" class="status-pill" :class="'status-' + (task.statusTone || 'active')">{{ task.status }}</text>
                </view>
                <text v-if="task.primaryTimeText" class="task-primary-time">{{ task.primaryTimeText }}</text>
                <text v-if="task.secondaryTimeText" class="task-secondary-time">{{ task.secondaryTimeText }}</text>
                <view class="card-bottom-row">
                  <view class="platform-tag">
                    <MyIcon name="Plane" color="#00d6b9" :size="12" />
                    <text class="ml-1">{{ task.group }}</text>
                  </view>
                  <view v-if="task.hasFile" class="attach-tag">
                    <MyIcon name="Paperclip" color="#9ca3af" :size="12" />
                    <text>{{ task.fileCount }}</text>
                  </view>
                </view>
              </view>
            </view>
          </view>

          <view class="timeline-end-node">
            <view class="end-dot"></view>
            <text class="end-text">行程结束</text>
          </view>

        </view>
        <view class="safe-area-bottom"></view>
      </scroll-view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { defineProps, defineEmits, ref, computed, watch } from 'vue';
import MyIcon from '../Icon/Icon.vue';

const props = defineProps({
  visible: { type: Boolean, default: false },
  fullScreen: { type: Boolean, default: false },
  selectedDateDisplay: { type: String, default: '' },
  selectedDateTasks: { type: Array, default: () => [] },
});

const emit = defineEmits(['update:visible', 'update:fullScreen', 'confirm']);

const isDeadlineModalVisible = computed({
  get: () => props.visible,
  set: (val) => emit('update:visible', val)
});

const isFullScreen = computed({
  get: () => props.fullScreen,
  set: (val) => emit('update:fullScreen', val)
});

const touchStartY = ref(0);
const scrollTop = ref(0);
const SWIPE_THRESHOLD = 40;

watch(() => props.visible, (visible) => {
  if (!visible) {
    isFullScreen.value = false;
    scrollTop.value = 0;
  }
});

const toggleFullScreen = () => {
  isFullScreen.value = !isFullScreen.value;
  scrollTop.value = 0;
};

const handleOverlayClose = () => {
  isFullScreen.value = false;
  isDeadlineModalVisible.value = false;
};

const blockTouchMove = () => {};

const handleContentTouchStart = (event: any) => {
  touchStartY.value = event?.touches?.[0]?.clientY ?? 0;
};

// 🌟 核心修改区：动态拦截外层滑动事件 🌟
const handleWindowTouchMove = (e: any) => {
  // 如果是半屏状态，阻止默认滑动和冒泡，确保用户向上拖拽时页面顺畅
  // 如果是全屏状态，放行事件，让内部的 scroll-view 正常工作
  if (!isFullScreen.value) {
    if (e.preventDefault) e.preventDefault();
    if (e.stopPropagation) e.stopPropagation();
  }
};

const handleContentTouchEnd = (event: any) => {
  const endY = event?.changedTouches?.[0]?.clientY ?? touchStartY.value;
  const deltaY = endY - touchStartY.value;

  // 向上滑动拉起全屏
  if (deltaY <= -SWIPE_THRESHOLD && !isFullScreen.value) {
    isFullScreen.value = true;
    scrollTop.value = 0;
    return;
  }

  // 向下滑动并且滚动条在顶部附近时，收起半屏
  if (deltaY >= SWIPE_THRESHOLD && isFullScreen.value && scrollTop.value <= 4) {
    isFullScreen.value = false;
  }
};

const handleScroll = (event: any) => {
  scrollTop.value = event?.detail?.scrollTop ?? 0;
};

const handleScrollToUpper = () => {
  scrollTop.value = 0;
};

const syncToSystemCalendar = () => {
  if (props.selectedDateTasks.length === 0) return;
  emit('confirm');
};

const getTaskTypeIcon = (itemType: string): string => {
  const iconMap: Record<string, string> = {
    'TASK': 'CheckSquare',
    'SCHEDULE': 'Calendar',
    'FILE': 'Paperclip'
  };
  return iconMap[itemType] || 'CheckSquare';
};

const getImportanceGradientClass = (percentage: number): string => {
  if (percentage >= 90) return 'bg-grad-red';
  if (percentage >= 70) return 'bg-grad-orange';
  if (percentage >= 50) return 'bg-grad-blue';
  return 'bg-grad-purple';
};
</script>

<style scoped>
/* --- 🗂️ 抽屉基础结构 --- */
.timeline-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(17, 24, 39, 0.5); backdrop-filter: blur(4px);
  z-index: 1000; opacity: 0; visibility: hidden;
  transition: all 0.3s ease;
}
.timeline-overlay.is-visible { opacity: 1; visibility: visible; }

.timeline-sheet {
  position: fixed; left: 0; right: 0; bottom: 0;
  background: #f8fafc; border-radius: 28px 28px 0 0;
  z-index: 1001; display: flex; flex-direction: column;
  box-shadow: 0 -10px 40px rgba(0,0,0,0.15);
  transform: translateY(calc(100% + 50px)); 
  transition: transform 0.4s cubic-bezier(0.32, 1.15, 0.45, 1), height 0.3s ease;
}
.timeline-sheet.is-visible { transform: translateY(0); }
.sheet-half { height: 65vh; }
.sheet-full { height: 92vh; } 

.drag-handle-area { 
  width: 100%; height: 24px; display: flex; justify-content: center; align-items: flex-end; padding-bottom: 8px; cursor: grab;
}
.drag-indicator { width: 36px; height: 4px; background: #cbd5e1; border-radius: 2px; }

.sheet-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 24px 20px; background: transparent;
}
.header-left { display: flex; flex-direction: column; gap: 4px; }
.date-title { font-size: 22px; font-weight: 800; color: var(--gray-900); }
.date-subtitle { font-size: 13px; color: var(--gray-500); }

.sync-btn {
  display: flex; align-items: center; gap: 4px; background: #eff6ff;
  padding: 6px 12px; border-radius: 16px; border: 1px solid #dbeafe;
  color: var(--blue-600); font-size: 13px; font-weight: 600;
}
.sync-btn:active { background: #dbeafe; }

/* --- ⏳ 核心时间轴 UI --- */

/* 🌟 核心修改区：锁定父级高度，激活 flex 计算 🌟 */
.timeline-scroll-window { 
  flex: 1; 
  overflow: hidden; 
  display: flex; 
  flex-direction: column;
  height: 0; 
}

/* 🌟 核心修改区：给予 scroll-view 明确的高度 🌟 */
.timeline-scroll-area { 
  flex: 1; 
  height: 100%;
  padding: 0 20px; 
}

.empty-state-timeline {
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  padding: 80px 20px 40px; opacity: 0.7;
}
.empty-state-text { font-size: 16px; color: var(--gray-500); margin-top: 16px; font-weight: 500; }

.timeline-container { position: relative; padding-top: 10px; }

.timeline-pillar {
  position: absolute; 
  top: 16px; bottom: 0; left: 60px;
  width: 3px; 
  border-radius: 2px;
  z-index: 1;
  background: linear-gradient(
    to bottom, 
    #FFD074 0%, 
    #3B82F6 25%, 
    #6366F1 50%, 
    #A855F7 75%, 
    #1E1B4B 100% 
  );
  box-shadow: 0 0 8px rgba(59, 130, 246, 0.2);
}

.timeline-node {
  display: flex; align-items: flex-start; margin-bottom: 24px; position: relative; z-index: 2;
}

.time-block {
  width: 52px; display: flex; flex-direction: column; align-items: flex-end; padding-top: 2px;
}
.time-main { font-size: 15px; font-weight: 700; color: var(--gray-900); line-height: 1; }
.time-duration { font-size: 11px; color: var(--gray-500); margin-top: 4px; font-weight: 500; }
.time-block-muted .time-main { color: #9ca3af; }
.time-block-muted .time-duration { color: #cbd5e1; }

.node-dot {
  width: 12px; height: 12px; border-radius: 50%; border: 3px solid #f8fafc;
  margin: 2px 14px 0 15px; flex-shrink: 0; box-shadow: 0 0 0 1px #cbd5e1;
}
.node-dot.bg-high { background: var(--red-500); box-shadow: 0 0 0 1px var(--red-200); }
.node-dot.bg-medium { background: var(--orange-500); box-shadow: 0 0 0 1px var(--orange-200); }
.node-dot.bg-low { background: var(--green-500); box-shadow: 0 0 0 1px var(--green-200); }
.node-dot.bg-muted { background: #cbd5e1; box-shadow: 0 0 0 1px #e5e7eb; }

.time-card {
  flex: 1; background: #ffffff; border-radius: 14px; position: relative;
  box-shadow: 0 4px 12px rgba(0,0,0,0.04); overflow: hidden;
  border: 1px solid rgba(0,0,0,0.03);
  transition: transform 0.2s ease;
}
.time-card:active { transform: scale(0.98); background: #fdfdfd; }
.time-card-muted {
  background: #f8fafc;
  border-color: #e5e7eb;
  box-shadow: none;
  opacity: 0.78;
}

.card-border-left { position: absolute; left: 0; top: 0; bottom: 0; width: 4px; }
.card-border-left.priority-high { background: var(--red-500); }
.card-border-left.priority-medium { background: var(--orange-400); }
.card-border-left.priority-low { background: var(--green-500); }
.card-border-left.priority-muted { background: #cbd5e1; }

.card-inner { padding: 14px 16px; display: flex; flex-direction: column; gap: 8px; }
.card-top-row { display: flex; align-items: flex-start; justify-content: space-between; gap: 8px; }
.task-name { font-size: 15px; font-weight: 600; color: var(--gray-900); line-height: 1.4; flex: 1; }
.task-primary-time { font-size: 13px; color: var(--gray-800); font-weight: 600; }
.task-secondary-time { font-size: 12px; color: var(--gray-500); line-height: 1.4; }
.time-card-muted .task-name,
.time-card-muted .task-primary-time { color: #6b7280; }
.time-card-muted .task-secondary-time,
.time-card-muted .platform-tag,
.time-card-muted .attach-tag { color: #94a3b8; }
.time-card-muted .attach-tag { background: #f1f5f9; }
.status-pill {
  flex-shrink: 0;
  padding: 2px 8px;
  border-radius: 999px;
  font-size: 11px;
  font-weight: 600;
}
.status-active { background: #eff6ff; color: #2563eb; }
.status-expired { background: #f1f5f9; color: #64748b; }
.status-done { background: #f0fdf4; color: #16a34a; }

.card-bottom-row { display: flex; justify-content: space-between; align-items: center; }
.platform-tag { display: flex; align-items: center; font-size: 12px; color: var(--gray-500); font-weight: 500; }
.attach-tag { display: flex; align-items: center; gap: 4px; font-size: 11px; color: var(--gray-500); background: var(--gray-100); padding: 2px 6px; border-radius: 10px; }

.timeline-end-node { display: flex; align-items: center; margin-left: 56px; padding-bottom: 40px; }
.end-dot { width: 8px; height: 8px; border-radius: 50%; background: var(--gray-300); border: 2px solid #f8fafc; margin: 0 17px 0 0; z-index: 2; }
.end-text { font-size: 12px; color: var(--gray-400); font-weight: 500; }
.safe-area-bottom { height: 30px; }

/* --- 🔧 工具类 --- */
.ml-1 { margin-left: 4px; }
.priority-high { background: var(--red-500); }
.priority-medium { background: var(--orange-400); }
.priority-low { background: var(--green-500); }
</style>