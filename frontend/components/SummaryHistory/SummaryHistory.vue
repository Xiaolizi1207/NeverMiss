<template>
  <page-meta :page-style="isReportModalVisible ? 'overflow: hidden;' : 'overflow: auto;'"></page-meta>

  <view class="container">
    <view class="header">
      <view class="title-row">
        <MyIcon :name="item.Clock.key" :size="24" :color="item.Clock.blue"></MyIcon>
        <text class="page-title">往期简报</text>
      </view>
      <text class="page-subtitle">AI 每日智能生成记录</text>
    </view>

    <view class="stats-grid">
      <view class="stat-card bg-grad-indigo">
        <text class="stat-num">8</text>
        <text class="stat-label">简报总数</text>
      </view>
      <view class="stat-card bg-grad-cyan">
        <text class="stat-num">53</text>
        <text class="stat-label">累计任务</text>
      </view>
      <view class="stat-card bg-grad-pink">
        <text class="stat-num">61</text>
        <text class="stat-label">涉及文件</text>
      </view>
    </view>

    <view class="timeline-section">
      <view class="section-header">
        <text class="section-title">近期简报</text>
        <view class="btn-ghost">
          <text class="btn-ghost-text">导出全部</text>
        </view>
      </view>

      <view v-for="summary in summaries" :key="String(summary.id)" class="history-card">
        <view class="card-padding">
          <view class="card-top">
            <view class="top-left">
              <view class="icon-box bg-grad-indigo">
                <MyIcon :name="item.FileText.key" :size="24" :color="item.FileText.white"></MyIcon> 
              </view>
              <view>
                <text class="date-title">{{ summary.title }}</text>
                <text class="date-full">{{ summary.fullDate }}</text>
              </view>
            </view>
            
            <view v-if="summary.status === 'current'" class="badge badge-active">
              <text class="badge-text-active">生效中</text>
            </view>
            <view v-else class="badge badge-gray">
              <text class="badge-text-gray">已归档</text>
            </view>
          </view>

          <text class="preview-text">{{ summary.preview }}</text>

          <view class="mini-stats">
            <view class="mini-stat-item bg-blue-50">
              <MyIcon :name="item.CheckSquare.key" :size="14" :color="item.CheckSquare.blue"></MyIcon>
              <text class="mini-num">{{ summary.tasksCount }}</text>
              <text class="mini-label">任务</text>
            </view>
            <view class="mini-stat-item bg-purple-50">
              <MyIcon :name="item.Paperclip.key" :size="14" :color="item.Paperclip.purple"></MyIcon>
              <text class="mini-num">{{ summary.filesCount }}</text>
              <text class="mini-label">文件</text>
            </view>
            <view class="mini-stat-item bg-green-50">
              <MyIcon :name="item.FileText.key" :size="14" :color="item.FileText.green"></MyIcon>
              <text class="mini-num">{{ summary.messagesAnalyzed }}</text>
              <text class="mini-label">消息</text>
            </view>
          </view>

      <view class="actions-row">
        <view class="btn btn-outline flex-1" @click="openReport(summary)">
          <MyIcon :name="item.Eye.key" :size="14" :color="item.Eye.black"></MyIcon>
          <text class="btn-text">查看完整简报</text>
        </view>
        <view class="btn btn-ghost" @click="openExportModal(summary)">
          <MyIcon :name="item.Download.key" :size="14" :color="item.Download.black"></MyIcon>   
        </view>
      </view>

      <SmartModal
        v-model:visible="isExportModalVisible"
        title="导出简报"
        confirmText="确认导出"
        @confirm="handleExport"
      >
        <template #titleIcon>
          <MyIcon :name="item.Download.key" :size="18" :color="item.Download.blue" />
        </template>
        <template #buttonIcon>
          <MyIcon :name="item.FileText.key" :size="16" :color="item.FileText.white" />
        </template>

        <view class="export-options">
          <view 
            class="option-item" 
            :class="{ 'active': selectedExportFormat === 'pdf' }"
            @click="selectedExportFormat = 'pdf'"
          >
            <MyIcon :name="item.FileText.key" :size="20" :color="selectedExportFormat === 'pdf' ? '#3b82f6' : '#6b7280'" />
            <text class="option-text">导出为 PDF</text>
            <view class="radio-circle" :class="{ 'radio-checked': selectedExportFormat === 'pdf' }"></view>
          </view>
          
          <view 
            class="option-item" 
            :class="{ 'active': selectedExportFormat === 'markdown' }"
            @click="selectedExportFormat = 'markdown'"
          >
            <MyIcon :name="item.FileText.key" :size="20" :color="selectedExportFormat === 'markdown' ? '#3b82f6' : '#6b7280'" />
            <text class="option-text">导出为 Markdown</text>
            <view class="radio-circle" :class="{ 'radio-checked': selectedExportFormat === 'markdown' }"></view>
          </view>
        </view>
      </SmartModal>
        </view>

        <view v-if="summary.status === 'current'" class="active-bar">
          <text class="active-bar-text">当前最新简报</text>
          <MyIcon :name="item.ChevronRight.key" :size="16" :color="item.ChevronRight.gray"></MyIcon>
        </view>
      </view>
    </view>

    <view class="btn btn-outline w-full mb-16">
      <text class="btn-text">加载更多历史记录</text>
    </view>

    <view class="weekly-card bg-grad-weekly">
      <view class="weekly-header">
        <view class="icon-circle">
          <MyIcon :name="item.Clock.key" :size="24" :color="item.Clock.blue"></MyIcon>
        </view>
        <view>
          <text class="weekly-title">周度总结</text>
          <text class="weekly-date">2025年11月11日 - 11月17日</text>
        </view>
      </view>
      <text class="weekly-desc">
        本周概览：8天内完成了53项任务。产品发布准备工作进展顺利，团队协作高效，关键里程碑已按时达成。
      </text>
      <view class="btn btn-white w-full">
        <text class="btn-text-purple">查看周报详情</text>
      </view>
    </view>
    <view
      class="report-overlay"
      :class="{ 'is-visible': isReportModalVisible }"
      @click="closeReport"
      @touchmove.stop.prevent="blockTouchMove"
    ></view>
    
    <view 
      class="report-sheet" 
      :class="[
        { 'is-visible': isReportModalVisible },
        isFullScreen ? 'sheet-full' : 'sheet-half'
      ]"
    >
      <view class="sheet-safe-header" @touchmove.stop.prevent="blockTouchMove">
        <view class="drag-handle-area" @click="toggleFullScreen">
          <view class="drag-indicator"></view>
        </view>

        <view class="sheet-header">
          <view class="header-left">
            <text class="sheet-main-title">{{ activeReport?.title }}</text>
            <text class="sheet-sub-title">{{ activeReport?.fullDate }} 简报详情</text>
          </view>
          <view class="close-btn" @click="closeReport">
            <text class="close-text">关闭</text>
          </view>
        </view>
      </view>

      <view
        class="report-scroll-window"
        @touchstart="handleTouchStart"
        @touchend="handleTouchEnd"
      >
        <scroll-view
          :scroll-y="isFullScreen"
          class="report-scroll-area"
          @scroll="handleScroll"
          @scrolltoupper="handleScrollToUpper"
        >
          <view class="markdown-container">
            <view v-if="activeReport" class="md-mock-content">
              <text class="md-h2">概览</text>
              <text class="md-p">{{ activeReport.preview }}</text>
              
              <text class="md-h2">核心数据</text>
              <view class="md-list">
                <text class="md-li">• 任务总计: {{ activeReport.tasksCount }}项</text>
                <text class="md-li">• 涉及文件: {{ activeReport.filesCount }}份</text>
                <text class="md-li">• 分析消息: {{ activeReport.messagesAnalyzed }}条</text>
              </view>

              <text class="md-h2">大模型智能洞察</text>
              <view class="md-quote">
                <text class="md-quote-text">团队正在全力推进 Q4 目标，整体节奏紧凑。建议优先处理积压的代码评审环节，以释放开发瓶颈。</text>
              </view>
              
              <text class="md-h2">下一步建议</text>
              <text class="md-p">1. 安排明天早上的站会确认演示反馈的修复进度。</text>
              <text class="md-p">2. 归档本周已完成的旧版设计资源。</text>
              <text class="md-p">3. 关注系统报警日志，准备应对接下来的高并发测试。</text>
              
              <view class="safe-area-bottom"></view>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import MyIcon from "../Icon/Icon.vue";
import { reactive } from 'vue';
import SmartModal from '../SmartModal/SmartModal.vue';

const item = reactive({
  Clock: { key: "Clock", blue: "#4f46e5" },
  FileText: { key: "FileText", white: "#ffffff", green: "#16a34a", black: "#374151" },
  Paperclip: { key: "Paperclip", purple: "#9333ea" },
  CheckSquare: { key: "CheckSquare", blue: "#2563eb" },
  ChevronRight: { key: "ChevronRight", gray: "#9ca3af" },
  Download: { key: "Download", black: "#374151" },
  Eye: { key: "Eye", black: "#374151" },
});

const summaries = [
  { id: '1', title: '今日事务繁忙', fullDate: '2025年11月17日 周一', preview: '包含3项紧急任务、2个项目截止节点及5个新设计文件。重点关注：代码评审、客户演示复盘、UI设计定稿。', tasksCount: 8, filesCount: 5, messagesAnalyzed: 247, status: 'current' },
  { id: '2', title: '周末规划与复盘', fullDate: '2025年11月16日 周日', preview: '周末协同：处理少量事务。规划下周工作重点，审查战略文档，并确认了2项后续跟进任务。', tasksCount: 2, filesCount: 3, messagesAnalyzed: 89, status: 'completed' },
  { id: '3', title: '紧急热修复', fullDate: '2025年11月15日 周六', preview: '事务较少：晚间进行了紧急 Bug 修复协调，快速部署已成功完成。', tasksCount: 1, filesCount: 1, messagesAnalyzed: 34, status: 'completed' }
];

// ======== 抽屉与交互逻辑 ========
const isReportModalVisible = ref(false);
const isFullScreen = ref(false);
const activeReport = ref<any>(null);

const touchStartY = ref(0);
const scrollTop = ref(0);
const SWIPE_THRESHOLD = 40;

const openReport = (summary: any) => {
  activeReport.value = summary;
  isReportModalVisible.value = true;
  isFullScreen.value = false;
  scrollTop.value = 0;
};

const closeReport = () => {
  isFullScreen.value = false;
  isReportModalVisible.value = false;
};

const toggleFullScreen = () => {
  isFullScreen.value = !isFullScreen.value;
  scrollTop.value = 0;
};

const blockTouchMove = () => {};

// 处理抽屉头部上滑/下滑逻辑（不再拦截滚动行为，只负责计算手势）
const handleTouchStart = (event: any) => {
  touchStartY.value = event?.touches?.[0]?.clientY ?? 0;
};

const handleTouchEnd = (event: any) => {
  const endY = event?.changedTouches?.[0]?.clientY ?? touchStartY.value;
  const deltaY = endY - touchStartY.value;

  if (deltaY <= -SWIPE_THRESHOLD && !isFullScreen.value) {
    isFullScreen.value = true;
    scrollTop.value = 0;
    return;
  }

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
// ======== 导出弹窗交互逻辑 ========
const isExportModalVisible = ref(false);
const exportTargetReport = ref<any>(null); // 记录当前要导出的是哪条数据
const selectedExportFormat = ref('pdf'); // 默认选中 pdf

// 打开弹窗
const openExportModal = (summary: any) => {
  exportTargetReport.value = summary;
  selectedExportFormat.value = 'pdf'; // 每次打开重置为默认选项
  isExportModalVisible.value = true;
};

// 确认导出
const handleExport = () => {
  if (!exportTargetReport.value) return;
  
  // 这里写你的实际导出请求逻辑
  console.log(`准备将【${exportTargetReport.value.title}】导出为 ${selectedExportFormat.value}`);
  
  // 模拟一个提示
  uni.showToast({
    title: '已加入下载队列',
    icon: 'success'
  });
};
</script>

<style scoped lang="scss">
/* ====== 基础布局 ====== */
.container { padding: 16px; padding-bottom: 100px; }
.w-full { width: 100%; }
.mb-16 { margin-bottom: 16px; }
.ml-2 { margin-left: 8px; }
.flex-1 { flex: 1; }
.justify-start { justify-content: flex-start; }


/* Header */
.header { padding-top: 16px; margin-bottom: 16px; }
.title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.page-title { font-size: 20px; font-weight: 600; color: var(--gray-900); }
.page-subtitle { font-size: 14px; color: var(--gray-600); margin-left: 32px; }

/* Stats Grid */
.stats-grid { 
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 12px; margin-bottom: 16px; 
}
.stat-card { 
  padding: 12px; border-radius: 16px; display: flex; flex-direction: column;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); color: white;
}
.bg-grad-indigo { background: linear-gradient(135deg, var(--indigo-500), var(--purple-600)); }
.bg-grad-cyan { background: linear-gradient(135deg, var(--blue-500), var(--cyan-500)); }
.bg-grad-pink { background: linear-gradient(135deg, var(--purple-500), var(--pink-500)); }
.stat-num { font-size: 24px; font-weight: 600; margin-bottom: 4px; display: block; }
.stat-label { font-size: 12px; opacity: 0.8; }

/* Timeline Section */
.timeline-section { margin-bottom: 16px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.section-title { font-size: 16px; font-weight: 600; color: var(--gray-900); }
.btn-ghost { padding: 4px 8px; border-radius: 6px; }
.btn-ghost-text { font-size: 12px; color: var(--gray-600); }

/* History Card */
.history-card { 
  background: white; border-radius: 16px; margin-bottom: 16px; 
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); overflow: hidden;
}
.card-padding { padding: 16px; }
.card-top { display: flex; justify-content: space-between; align-items: flex-start; margin-bottom: 12px; }
.top-left { display: flex; align-items: center; gap: 12px; }
.icon-box { 
  width: 48px; height: 48px; border-radius: 12px; 
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
.date-title { font-size: 16px; font-weight: 600; color: var(--gray-900); display: block; margin-bottom: 2px;}
.date-full { font-size: 12px; color: var(--gray-500); }

/* Status Badge */
.badge { padding: 2px 8px; border-radius: 9999px; }
.badge-active { background: var(--green-50); }
.badge-text-active { font-size: 12px; color: var(--green-700); font-weight: 500; }
.badge-gray { background: var(--gray-100); }
.badge-text-gray { font-size: 12px; color: var(--gray-600); }
.preview-text { font-size: 14px; color: var(--gray-700); line-height: 1.5; margin-bottom: 12px; display: block; }

/* Mini Stats */
.mini-stats { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; margin-bottom: 12px; }
.mini-stat-item { 
  padding: 8px; border-radius: 8px; 
  display: flex; flex-direction: column; align-items: center; justify-content: center; gap: 4px;
}
.bg-blue-50 { background: var(--blue-50); }
.bg-purple-50 { background: var(--purple-50); }
.bg-green-50 { background: var(--green-50); }
.mini-num { font-size: 16px; font-weight: 600; color: var(--gray-900); }
.mini-label { font-size: 12px; color: var(--gray-600); }

/* Buttons */
.actions-row { display: flex; gap: 8px; }
.btn { 
  display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 8px 12px; border-radius: 8px;
}
.btn-outline { border: 1px solid var(--gray-200); background: white; }
.btn-text { font-size: 12px; color: var(--gray-700); font-weight: 500; }

/* Quick Access Bar */
.active-bar { 
  padding: 8px 16px; background: linear-gradient(to right, var(--blue-50), var(--purple-50));
  border-top: 1px solid var(--blue-100);
  display: flex; justify-content: space-between; align-items: center;
}
.active-bar-text { font-size: 12px; color: var(--gray-700); }

/* Weekly Card */
.weekly-card { 
  padding: 20px; border-radius: 24px; margin-bottom: 16px;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1); color: white;
}
.bg-grad-weekly { background: linear-gradient(135deg, var(--indigo-500), var(--purple-600), var(--pink-600)); }
.weekly-header { display: flex; align-items: center; gap: 12px; margin-bottom: 12px; }
.icon-circle { 
  width: 48px; height: 48px; border-radius: 16px; background: rgba(255,255,255,0.2);
  backdrop-filter: blur(4px); display: flex; align-items: center; justify-content: center;
}
.weekly-title { font-size: 16px; font-weight: 600; display: block; margin-bottom: 2px; }
.weekly-date { font-size: 14px; opacity: 0.8; }
.weekly-desc { font-size: 14px; line-height: 1.5; margin-bottom: 16px; display: block; opacity: 0.95; }
.btn-white { background: white; width: 100%; }
.btn-text-purple { color: var(--purple-600); font-size: 14px; font-weight: 500; }

/* ====== 弹窗内部选项样式 ====== */
.export-options { 
  display: flex; 
  flex-direction: column; 
  gap: 12px; 
}
.option-item {
  display: flex; 
  align-items: center; 
  padding: 14px 16px; 
  border-radius: 12px;
  background: var(--gray-50, #f9fafb); 
  border: 1px solid transparent; 
  transition: all 0.2s ease;
}
.option-item:active {
  transform: scale(0.98);
}
.option-item.active {
  background: var(--blue-50, #eff6ff); 
  border-color: var(--blue-200, #bfdbfe);
}
.option-text { 
  flex: 1; 
  margin-left: 12px; 
  font-size: 15px; 
  color: var(--gray-700, #374151); 
  font-weight: 500; 
}
.option-item.active .option-text { 
  color: var(--blue-700, #1d4ed8); 
}

/* 纯 CSS 手搓精美单选框 */
.radio-circle {
  width: 18px; 
  height: 18px; 
  border-radius: 50%; 
  border: 2px solid var(--gray-300, #d1d5db);
  display: flex; 
  align-items: center; 
  justify-content: center;
  transition: all 0.2s;
}
.radio-checked {
  border-color: #3b82f6;
}
.radio-checked::after {
  content: ''; 
  width: 10px; 
  height: 10px; 
  border-radius: 50%; 
  background: #3b82f6;
  animation: scaleIn 0.2s cubic-bezier(0.34, 1.56, 0.64, 1);
}

@keyframes scaleIn {
  from { transform: scale(0); }
  to { transform: scale(1); }
}

/* ====== 新增：简报详情滑动抽屉 ====== */
.report-overlay {
  position: fixed; top: 0; left: 0; right: 0; bottom: 0;
  background: rgba(17, 24, 39, 0.5); backdrop-filter: blur(4px);
  z-index: 1000; opacity: 0; visibility: hidden;
  transition: all 0.3s ease;
}
.report-overlay.is-visible { opacity: 1; visibility: visible; }

.report-sheet {
  position: fixed; left: 0; right: 0; bottom: 0;
  background: #ffffff; border-radius: 28px 28px 0 0;
  z-index: 1001; display: flex; flex-direction: column;
  box-shadow: 0 -10px 40px rgba(0,0,0,0.15);
  
  /* 👇 核心修改：原来是 100%，现在改成 calc(100% + 50px)，把阴影也塞到屏幕外面 */
  transform: translateY(calc(100% + 50px)); 
  
  transition: transform 0.4s cubic-bezier(0.32, 1.15, 0.45, 1), height 0.3s ease;
}
.report-sheet.is-visible { transform: translateY(0); }
.sheet-half { height: 65vh; }
.sheet-full { height: 92vh; } 

.drag-handle-area { 
  width: 100%; height: 24px; display: flex; justify-content: center; align-items: flex-end; padding-bottom: 8px; cursor: grab;
}
.drag-indicator { width: 36px; height: 4px; background: #cbd5e1; border-radius: 2px; }

.sheet-header {
  display: flex; justify-content: space-between; align-items: center;
  padding: 10px 24px 16px; background: transparent;
  border-bottom: 1px solid var(--gray-100);
}
.header-left { display: flex; flex-direction: column; gap: 4px; }
.sheet-main-title { font-size: 20px; font-weight: 800; color: var(--gray-900); }
.sheet-sub-title { font-size: 13px; color: var(--gray-500); }

.close-btn {
  padding: 6px 12px; background: var(--gray-100); border-radius: 16px;
  display: flex; align-items: center; justify-content: center;
}
.close-text { font-size: 12px; font-weight: 600; color: var(--gray-600); }

/* 滚动区域核心 */
.report-scroll-window { 
  flex: 1; overflow: hidden; display: flex; flex-direction: column; height: 0; 
}
.report-scroll-area { 
  flex: 1; height: 100%; padding: 0 24px; 
}

/* Markdown 预留容器风格模拟 (尽量贴合整体色调) */
.markdown-container { padding-top: 20px; }
.md-mock-content { display: flex; flex-direction: column; gap: 16px; }
.md-h2 { font-size: 16px; font-weight: 700; color: var(--gray-900); margin-top: 8px; display: block; }
.md-p { font-size: 15px; line-height: 1.6; color: var(--gray-700); display: block; }
.md-list { display: flex; flex-direction: column; gap: 6px; padding-left: 4px; }
.md-li { font-size: 15px; color: var(--gray-700); display: block; }
.md-quote {
  padding: 12px 16px; background: var(--blue-50); border-left: 4px solid var(--blue-500);
  border-radius: 0 8px 8px 0; margin: 4px 0;
}
.md-quote-text { font-size: 14px; line-height: 1.6; color: var(--blue-900); display: block;}

.safe-area-bottom { height: 40px; }
</style>