<template>
  <view class="container">
    <SmartToast ref="myToast" />

    <view class="header">
      <view class="title-row">
        <MyIcon :name="item.sparkles.key" :size="24" :color="item.sparkles.purple" />
        <text class="page-title">AI 智能洞察中心</text>
      </view>
      <text class="page-subtitle">群聊关键信息智能提取</text>
    </view>

    <view class="stats-grid">
      <view class="stat-card bg-grad-purple card-entrance" style="animation-delay: 0ms;">
        <text class="stat-num">{{ animatedStats.insights }}</text>
        <text class="stat-label">今日洞察</text>
      </view>
      <view class="stat-card bg-grad-red card-entrance" style="animation-delay: 100ms;">
        <text class="stat-num">{{ animatedStats.highPriority }}</text>
        <text class="stat-label">高优先级</text>
      </view>
      <view class="stat-card bg-grad-blue card-entrance" style="animation-delay: 200ms;">
        <text class="stat-num">{{ animatedStats.analyzed }}</text>
        <text class="stat-label">已分析消息</text>
      </view>
    </view>

    <scroll-view scroll-x="true" class="filter-scroll" :show-scrollbar="false">
      <view class="filter-row">
        <view 
          v-for="filter in filterList" 
          :key="filter.type"
          class="chip chip-interactive"
          :class="{ 'chip-active': activeFilter === filter.type, 'chip-outline': activeFilter !== filter.type }"
          @click="switchFilter(filter.type)"
        >
          <text :class="{ 'chip-text-active': activeFilter === filter.type, 'chip-text': activeFilter !== filter.type }">{{ filter.label }}</text>
        </view>
      </view>
    </scroll-view>

    <view class="timeline-section">
      <text class="section-heading">今日动态</text>
      
      <view class="insight-list-wrapper">
        <view 
          v-for="(insight, index) in insightsList" 
          :key="String(insight.id)" 
          class="insight-card card-list-entrance"
          :class="{ 'resolved-collapse': insight.isResolved }"
          :style="{ 'animation-delay': (index * 100) + 'ms' }"
        >
          <view class="card-padding">
            <view class="card-top">
              <view class="icon-square" :class="getImportanceGradientClass(insight.importanceScore)">
                <MyIcon :name="getTaskTypeIcon(insight.taskType)" :size="16" color="#ffffff" />
              </view>
              
              <view class="card-body">
                <view class="tags-list">
                  <view v-for="tag in insight.tags" :key="tag" class="tag-outline">
                    <text class="tag-text">{{ tag }}</text>
                  </view>
                </view>
                
                <text class="insight-title">{{ insight.extractedPhrase }}</text>
                
                <view class="meta-row">
                  <view class="meta-item">
                    <MyIcon :name="item.clock.key" :size="14" color="#6b7280" />
                    <text class="meta-val">{{ insight.time }}</text>
                  </view>
                  <view class="meta-item">
                    <MyIcon :name="item.message.key" :size="14" color="#6b7280" />
                    <text class="meta-val">{{ insight.relatedMessages }} 条消息</text>
                  </view>
                  <view v-if="insight.attachments > 0" class="meta-item">
                    <MyIcon :name="item.paperclip.key" :size="14" color="#6b7280" />
                    <text class="meta-val">{{ insight.attachments }} 个文件</text>
                  </view>
                </view>

                <view class="group-row">
                  <PlatformBadge :platformType="insight.platform" />
                  <text class="group-name">{{ insight.group }}</text>
                </view>

                <view class="score-row">
                  <text class="score-label">AI 重要度:</text>
                  <view class="progress-track">
                    <view 
                      class="progress-fill" 
                      :class="getImportanceGradientClass(insight.importanceScore)"
                      :style="{ width: insight.importanceScore + '%' }"
                    ></view>
                  </view>
                  <text class="score-val">{{ insight.importanceScore }}%</text>
                </view>
              </view>
            </view>

            <view class="reasoning-btn" @click="toggleInsight(insight.id)">
              <view class="btn-content">
                <MyIcon :name="item.sparkles.key" :size="16" :color="item.sparkles.purple" />
                <text class="btn-label">AI 智能分析详情</text>
              </view>
              <MyIcon 
                :name="expandedInsights.includes(insight.id) ? item.chevronUp.key : item.chevronDown.key" 
                :size="16" 
                :color="item.sparkles.purple" 
              />
            </view>

            <view v-if="expandedInsights.includes(insight.id)" class="reasoning-box">
              <view class="reasoning-inner">
                <MyIcon class="reasoning-icon" :name="item.sparkles.key" :size="16" :color="item.sparkles.purple" />
                <view class="reasoning-text-col">
                  <text class="reasoning-title">推荐理由:</text>
                  <text class="reasoning-body">{{ insight.aiReasoning }}</text>
                </view>
              </view>
            </view>
          </view>

          <view class="card-footer">
            <view class="action-btn btn-outline" @click="openContextDrawer(insight)">
              <text class="btn-outline-text">查看原文上下文</text>
            </view>
            <view class="action-btn btn-primary" @click="markAsResolved(insight.id)">
              <text class="btn-primary-text">标记为已处理</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="isLoading && insightsList.length === 0" class="loading-state">
      <text class="loading-text pulse-breath">加载中...</text>
    </view>

    <view v-else-if="insightsList.length === 0" class="empty-state">
      <text class="empty-text">暂无洞察数据</text>
    </view>

    <view v-else class="load-more-btn" @click="loadMoreInsights" :style="{ opacity: isLoading ? 0.6 : 1 }">
      <text class="load-more-text">{{ isLoading ? '加载中...' : '加载更多历史记录' }}</text>
    </view>

    <view class="info-card">
      <view class="info-inner">
        <MyIcon :name="item.sparkles.key" :size="20" :color="item.sparkles.purple" style="margin-top: 2px;" />
        <view class="info-content">
          <text class="info-title">智能过滤已开启</text>
          <text class="info-desc">AI 已自动为您提取群聊关键信息，并过滤了无关的闲聊内容。</text>
        </view>
      </view>
    </view>

    <view 
      v-if="isDrawerVisible" 
      class="drawer-mask" 
      @click="closeContextDrawer"
      @touchmove.stop.prevent="() => {}" 
    >
      <view class="drawer-content" :class="{ 'drawer-slide-up': isDrawerVisible }" @click.stop>
        <view class="drawer-header">
          <text class="drawer-title">场景还原: {{ currentDrawerData?.group }}</text>
          <view class="drawer-close" @click="closeContextDrawer">✕</view>
        </view>
        
        <scroll-view scroll-y class="chat-scroll-area">
          <view class="chat-container">
            <view class="time-divider"><text>今天 08:35</text></view>
            
            <view v-for="(msg, i) in currentDrawerData?.mockContext" :key="i" class="msg-row chat-entrance" :class="msg.isMe ? 'msg-right' : 'msg-left'" :style="{ 'animation-delay': (i * 80) + 'ms' }">
              <view v-if="!msg.isMe" class="chat-avatar bg-gray-300"><text>{{ msg.sender.substring(0,1) }}</text></view>
              
              <view class="msg-body">
                <text v-if="!msg.isMe" class="sender-name">{{ msg.sender }}</text>
                <view class="chat-bubble" :class="msg.isMe ? 'bubble-blue' : 'bubble-white'">
                  <text class="bubble-text">{{ msg.content }}</text>
                </view>
              </view>
              
              <view v-if="msg.isMe" class="chat-avatar bg-blue-500"><text>我</text></view>
            </view>
          </view>
        </scroll-view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { ref, reactive, onMounted } from 'vue';
import MyIcon from '../Icon/Icon.vue';
import SmartToast from '../SmartToast/SmartToast.vue';
import PlatformBadge from '../PlatformBadge/PlatformBadge.vue';
import { getInsightStats, getInsightTasksPage } from '@/api/insight';

const myToast = ref<InstanceType<typeof SmartToast> | null>(null);

// 固定的userId用于测试
const USER_ID = '2038885762736328706';

// 过滤类型列表
const filterList = ref([
  { type: 'ALL', label: '全部' },
  { type: 'DEADLINE', label: '截止日期' },
  { type: 'TASK', label: '任务' },
  { type: 'SCHEDULE', label: '日程' },
  { type: 'FILE', label: '交付物' },
  { type: 'URGENT', label: '紧急' }
]);

const activeFilter = ref('ALL');

const item = reactive({
  sparkles: { key: "Sparkles", purple: "#9333ea" },
  clock: { key: "Clock" },
  message: { key: "MessageSquare" },
  paperclip: { key: "Paperclip" },
  chevronDown: { key: "expand" },
  chevronUp: { key: "shrink" },
  alert: { key: "alert" },
  file: { key: "file" },
  calendar: { key: "Calendar" },
  trending: { key: "trendingup" }
});

// 根据后端的产物类型(TASK/DEADLINE/SCHEDULE/FILE) 映射到图标
const getTaskTypeIcon = (type: string) => {
  if (!type) return item.trending.key;
  const normalizedType = type.toUpperCase();
  switch (normalizedType) {
    case 'DEADLINE': return item.alert.key;
    case 'TASK': return item.file.key;
    case 'SCHEDULE': return item.calendar.key;
    case 'FILE': return item.file.key;
    default: return item.trending.key;
  }
};

const targetStats = { insights: 0, highPriority: 0, analyzed: 0 };
const animatedStats = reactive({ insights: 0, highPriority: 0, analyzed: 0 });
const isLoading = ref(true);
const currentPage = ref(1);
const pageSize = ref(10);

// 获取统计数据
const fetchStats = async () => {
  try {
    const stats = await getInsightStats();
    console.log(stats)
    // 后端返回的字段名: todayInsightCount, highPriorityCount, processedMessageCount
    targetStats.insights = stats.todayInsightCount || 0;
    targetStats.highPriority = stats.highPriorityCount || 0;
    targetStats.analyzed = stats.processedMessageCount || 0;
  } catch (error) {
    console.error('获取统计数据失败:', error);
    myToast.value?.show({ title: '获取数据失败', type: 'fail' });
  }
};

// 获取洞察列表
const fetchInsightList = async () => {
  try {
    isLoading.value = true;
    const query = {
      userId: USER_ID,
      filterType: activeFilter.value,
      current: currentPage.value,
      size: pageSize.value
    };
    console.log('请求参数:', query);
    
    const result = await getInsightTasksPage(query);
    console.log('API 返回数据:', result);
    
    // 映射后端数据到前端
    // 后端返回: { pageIndex, pageSize, total, pages, rows }
    if (result && result.rows && result.rows.length > 0) {
      console.log('开始映射数据，共', result.rows.length, '条');
      insightsList.value = result.rows.map(item => ({
        id: item.id?.toString() || '',
        extractedPhrase: item.title || '',
        taskType: item.itemType || 'TASK',
        time: item.taskCreationTime ? formatTime(item.taskCreationTime) : formatTime(item.createdAt),
        group: item.groupName || '',
        platform: mapPlatformType(item.platformType),
        importanceScore: item.importancePercentage || 0,
        tags: parseTags(item.tag),
        aiReasoning: item.aiReasoning || '暂无分析说明',
        attachments: item.fileCount || 0,
        relatedMessages: item.msgCount || 0,
        isResolved: item.status === 1,
        content: item.content,
        owners: item.owners || [],
        dueTime: item.dueTime,
        urgent: item.urgent || false,
        expired: item.expired || false,
        done: item.done || false
      }));
      console.log('映射后数据:', insightsList.value);
    } else {
      console.log('无数据或数据为空，result:', result);
      insightsList.value = [];
    }
  } catch (error) {
    console.error('获取洞察列表失败:', error);
    myToast.value?.show({ title: '获取列表失败', type: 'fail' });
  } finally {
    isLoading.value = false;
  }
};

// 辅助函数：格式化后端返回的时间
const formatTime = (dateStr: any) => {
  if (!dateStr) return '';
  try {
    const date = new Date(dateStr);
    const hours = date.getHours().toString().padStart(2, '0');
    const minutes = date.getMinutes().toString().padStart(2, '0');
    return `${hours}:${minutes}`;
  } catch {
    return '';
  }
};

// 辅助函数：平台类型映射
const mapPlatformType = (platformType: string) => {
  if (!platformType) return 'Discover';
  const type = platformType.toLowerCase();
  if (type.includes('wechat') || type === 'wechat') return 'WeChat';
  if (type.includes('dingtalk') || type === 'dingtalk') return 'DingTalk';
  if (type.includes('qq') || type === 'qq') return 'QQ';
  if (type.includes('feishu') || type === '飞书') return 'Feishu';
  if (type.includes('discover')) return 'Discover';
  if (type.includes('slack')) return 'Slack';
  if (type.includes('telegram')) return 'Telegram';
  return platformType;
};

// 辅助函数：解析后端传来的逗号分隔的标签tags字符串或数组
const parseTags = (tagsData: any) => {
  if (!tagsData) return [];
  // 如果是字符串（应牲处来丢失了空格或逗号后有空格），则 split，否则返回数组
  if (typeof tagsData === 'string') {
    return tagsData.split(',').map(tag => tag.trim()).filter(tag => tag);
  }
  return Array.isArray(tagsData) ? tagsData : [];
};

onMounted(() => {
  // 将测试的 userId 存储到本地存储，这样请求头能读到
  uni.setStorageSync('userId', USER_ID);
  
  // 先获取数据
  fetchStats();
  fetchInsightList();

  // 然后执行动画
  const duration = 1000; 
  const frames = 30;
  let step = 0;
  const timer = setInterval(() => {
    step++;
    const progress = step / frames;
    animatedStats.insights = Math.floor(targetStats.insights * progress);
    animatedStats.highPriority = Math.floor(targetStats.highPriority * progress);
    animatedStats.analyzed = Math.floor(targetStats.analyzed * progress);
    
    if (step >= frames) clearInterval(timer);
  }, duration / frames);
});

const expandedInsights = ref<string[]>([]);
const insightsList = ref<any[]>([]);

const toggleInsight = (id: string) => {
  if (expandedInsights.value.includes(id)) {
    expandedInsights.value = expandedInsights.value.filter(i => i !== id);
  } else {
    expandedInsights.value.push(id);
  }
};

// 🌟 核心修复：手动控制 class 实现消散坍缩，彻底告别 UniApp 移动端 transition-group 消失 Bug
const markAsResolved = (id: string) => {
  myToast.value?.show({ title: '已成功归档任务', type: 'success' });
  const targetIndex = insightsList.value.findIndex(item => item.id === id);
  if (targetIndex !== -1) {
    // 1. 先加上 class 触发变小、透明和高度收缩的动画
    insightsList.value[targetIndex].isResolved = true;
    
    // 2. 等待动画执行完毕（300ms），再将其从数据流中彻底移除
    setTimeout(() => {
      insightsList.value.splice(targetIndex, 1);
    }, 300);
  }
};

const isDrawerVisible = ref(false);
const currentDrawerData = ref<any>(null);

const openContextDrawer = (insight: any) => {
  currentDrawerData.value = insight;
  isDrawerVisible.value = true;
};
const closeContextDrawer = () => {
  isDrawerVisible.value = false;
  setTimeout(() => { currentDrawerData.value = null; }, 300);
};

// 切换过滤类型
const switchFilter = async (filterType: string) => {
  activeFilter.value = filterType;
  currentPage.value = 1;  // 重置到第一页
  await fetchInsightList();
};

const loadMoreInsights = async () => {
  currentPage.value++;
  await fetchInsightList();
};

const getImportanceGradientClass = (score: number) => {
  if (score >= 90) return 'bg-grad-red';
  if (score >= 80) return 'bg-grad-orange';
  if (score >= 70) return 'bg-grad-blue';
  return 'bg-grad-gray';
};
</script>

<style scoped lang="scss">

.container { padding: 16px; padding-bottom: 100px; }
.header { padding-top: 16px; margin-bottom: 16px; }
.title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.title-icon { color: var(--purple-600); }
.page-title { font-size: 20px; font-weight: 600; color: var(--gray-900); }
.page-subtitle { font-size: 14px; color: var(--gray-600); margin-left: 32px; }

.stats-grid { display: flex; justify-content: space-between; gap: 12px; margin-bottom: 16px; }
.stat-card { flex: 1; padding: 12px; border-radius: 16px; display: flex; flex-direction: column; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1); overflow: hidden; }
.bg-grad-purple { background: linear-gradient(135deg, var(--purple-500), var(--indigo-600)); }
.bg-grad-red { background: linear-gradient(135deg, var(--red-500), var(--orange-500)); }
.bg-grad-blue { background: linear-gradient(135deg, var(--blue-500), var(--cyan-500)); }
/* 🚀 修复点 1：找回丢失的渐变橙色 */
.bg-grad-orange { background: linear-gradient(135deg, var(--orange-400), var(--yellow-500)); }
.bg-grad-gray { background: linear-gradient(135deg, var(--gray-400), var(--gray-500)); }

.stat-num { font-size: 24px; font-weight: 600; color: white; margin-bottom: 4px; }
.stat-label { font-size: 12px; color: rgba(255,255,255,0.9); }

.filter-scroll { width: 100%; white-space: nowrap; margin-bottom: 16px; }
.filter-row { display: inline-flex; flex-wrap: nowrap; gap: 8px; padding-bottom: 4px; }
.chip { flex-shrink: 0; padding: 6px 12px; border-radius: 20px; border: 1px solid transparent; transition: all 0.3s ease; }
.chip-active { background: var(--purple-100); border-color: transparent; }
.chip-outline { border-color: var(--gray-200); background: transparent; }
.chip-text-active { color: var(--purple-700); font-size: 12px; font-weight: 500; }
.chip-text { color: var(--gray-700); font-size: 12px; font-weight: 500; }

.timeline-section { margin-bottom: 16px; }
.section-heading { font-size: 16px; font-weight: 600; color: var(--gray-900); margin-bottom: 12px; display: block; }
.insight-list-wrapper { display: flex; flex-direction: column; }

/* 修复点 2：平滑的 CSS 坍缩动画替代 Bug 频发的 transition-group */
.insight-card { 
  background: white; border-radius: 16px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); margin-bottom: 16px; overflow: hidden; 
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
  transform-origin: top;
  max-height: 800px; /* 给卡片设置一个足够高的高度，用于实现向 0 收缩的过渡效果 */
}
.resolved-collapse {
  opacity: 0 !important;
  transform: scale(0.9) !important;
  max-height: 0 !important;
  margin-bottom: 0 !important;
  padding: 0 !important;
  border: none !important;
}

.card-padding { padding: 16px; }
.card-top { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 12px; }
.icon-square { width: 40px; height: 40px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; box-shadow: 0 2px 4px rgba(0,0,0,0.1); }
.card-body { flex: 1; min-width: 0; }
.tags-list { display: flex; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.tag-outline { border: 1px solid var(--gray-200); border-radius: 4px; padding: 2px 6px; background: #FAFBFC; display: flex; align-items: center; justify-content: center; height: 24px; }
.tag-text { font-size: 12px; color: var(--gray-700); }
.insight-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 8px; line-height: 1.4; display: block; }
.meta-row { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.meta-item { display: flex; align-items: center; gap: 4px; }
.meta-val { font-size: 12px; color: var(--gray-500); }
.group-row { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.group-name { font-size: 13px; color: var(--gray-600); }
.score-row { display: flex; align-items: center; gap: 8px; }
.score-label { font-size: 12px; color: var(--gray-500); }
.progress-track { flex: 1; height: 8px; background: var(--gray-100); border-radius: 9999px; overflow: hidden; max-width: 120px; }
.progress-fill { height: 100%; border-radius: 9999px; transition: width 0.8s cubic-bezier(0.34, 1.56, 0.64, 1); }
.score-val { font-size: 12px; font-weight: 600; color: var(--gray-700); }
.reasoning-btn { display: flex; justify-content: space-between; align-items: center; padding: 8px 0; border-top: 1px solid transparent; }
.reasoning-btn:active { opacity: 0.7; }
.btn-content { display: flex; align-items: center; gap: 6px; }
.btn-label { font-size: 13px; color: var(--purple-600); font-weight: 500; }
.reasoning-box { margin-top: 12px; padding: 12px; background: linear-gradient(135deg, var(--purple-50), var(--indigo-50)); border: 1px solid var(--purple-100); border-radius: 12px; }
.reasoning-inner { display: flex; align-items: flex-start; gap: 8px; }
.reasoning-text-col { flex: 1; }
.reasoning-title { font-size: 12px; color: var(--purple-900); margin-bottom: 4px; display: block; font-weight: 600; }
.reasoning-body { font-size: 13px; color: var(--gray-700); line-height: 1.5; }
.card-footer { padding: 12px 16px; background: var(--gray-50); border-top: 1px solid var(--gray-100); display: flex; gap: 8px; }
.action-btn { flex: 1; padding: 8px; border-radius: 6px; display: flex; justify-content: center; align-items: center; cursor: pointer; transition: all 0.2s ease; }
.action-btn:active { opacity: 0.8; transform: scale(0.98); }
.btn-outline { border: 1px solid var(--gray-200); background: white; }
.btn-outline-text { font-size: 12px; color: var(--gray-700); font-weight: 500; }
.btn-primary { background: var(--blue-600); }
.btn-primary-text { font-size: 12px; color: white; font-weight: 500; }
.load-more-btn { width: 100%; padding: 12px; border: 1px solid var(--gray-200); border-radius: 8px; display: flex; justify-content: center; align-items: center; background: white; margin-bottom: 16px; }
.load-more-text { font-size: 14px; color: var(--gray-700); font-weight: 500; }

.loading-state { width: 100%; padding: 40px 16px; display: flex; justify-content: center; align-items: center; }
.loading-text { font-size: 14px; color: var(--gray-600); }

.empty-state { width: 100%; padding: 40px 16px; display: flex; justify-content: center; align-items: center; }
.empty-text { font-size: 14px; color: var(--gray-600); }
.info-card { padding: 16px; background: linear-gradient(to right, var(--purple-50), var(--blue-50)); border: 1px solid var(--purple-100); border-radius: 16px; }
.info-inner { display: flex; gap: 12px; align-items: flex-start; }
.info-content { flex: 1; }
.info-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.info-desc { font-size: 13px; color: var(--gray-700); line-height: 1.4; }



/* 沉浸式还原剧场：底部抽屉 */
.drawer-mask {
  position: fixed; inset: 0;
  background: rgba(17, 24, 39, 0.6);
  backdrop-filter: blur(5px);
  z-index: 1000;
  display: flex; flex-direction: column; justify-content: flex-end;
  animation: fadeIn 0.3s;
}
.drawer-content {
  height: 75vh;
  background: #f3f4f6;
  border-radius: 24px 24px 0 0;
  display: flex; flex-direction: column;
  transform: translateY(100%);
  transition: transform 0.4s cubic-bezier(0.16, 1, 0.3, 1);
}
.drawer-slide-up { transform: translateY(0); }

.drawer-header {
  padding: 16px 20px;
  background: #ffffff;
  border-radius: 24px 24px 0 0;
  display: flex; justify-content: space-between; align-items: center;
  border-bottom: 1px solid #e5e7eb;
}
.drawer-title { font-size: 16px; font-weight: 600; color: #111827; }
.drawer-close { width: 30px; height: 30px; border-radius: 15px; background: #f3f4f6; display: flex; align-items: center; justify-content: center; font-size: 14px; color: #6b7280; font-weight: bold; }

/* 🚀 修复点 3：移动端右侧溢出的群聊界面，加入 box-sizing 守护 */
.chat-scroll-area { flex: 1; padding: 16px; box-sizing: border-box; width: 100%; overflow-x: hidden; }
.chat-container { display: flex; flex-direction: column; gap: 16px; padding-bottom: 30px; box-sizing: border-box; width: 100%; }
.time-divider { text-align: center; margin-bottom: 8px; }
.time-divider text { font-size: 11px; color: #ffffff; background: #d1d5db; padding: 2px 8px; border-radius: 4px; }

.msg-row { display: flex; align-items: flex-start; width: 100%; gap: 10px; box-sizing: border-box; }
.msg-left { justify-content: flex-start; }
.msg-right { justify-content: flex-end; }

.chat-avatar { width: 36px; height: 36px; border-radius: 6px; display: flex; align-items: center; justify-content: center; color: white; font-size: 14px; font-weight: bold; flex-shrink: 0; }
.bg-gray-300 { background: #d1d5db; }
.bg-blue-500 { background: #3b82f6; }

.msg-body { max-width: 70%; display: flex; flex-direction: column; }
.msg-left .msg-body { align-items: flex-start; }
.msg-right .msg-body { align-items: flex-end; }

.sender-name { font-size: 11px; color: #6b7280; margin-bottom: 4px; margin-left: 2px; }

.chat-bubble { padding: 10px 14px; border-radius: 12px; font-size: 14px; line-height: 1.5; word-wrap: break-word; }
.bubble-white { background: #ffffff; color: #111827; border-top-left-radius: 4px; box-shadow: 0 1px 2px rgba(0,0,0,0.05); }
.bubble-blue { background: #93c5fd; color: #1e3a8a; border-top-right-radius: 4px; box-shadow: 0 1px 2px rgba(0,0,0,0.05); }
.bubble-text { word-break: break-all; }

/* ==================== 🎨 动画系统 ==================== */

/* 统计卡片入场动画 - 淡入 + 上升 */
@keyframes cardEntrance {
  from {
    opacity: 0;
    transform: translateY(30px);
  }
  to {
    opacity: 1;
    transform: translateY(0);
  }
}
.card-entrance {
  animation: cardEntrance 0.6s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
}

/* 列表卡片入场动画 - 淡入 + 从左向右滑入 */
@keyframes listCardEntrance {
  from {
    opacity: 0;
    transform: translateX(-20px);
  }
  to {
    opacity: 1;
    transform: translateX(0);
  }
}
.card-list-entrance {
  animation: listCardEntrance 0.5s ease-out forwards;
}

/* 筛选芯片交互动画 */
.chip-interactive {
  transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.chip-interactive:active {
  transform: scale(0.95);
}

/* 脉冲呼吸动画 - 加载状态 */
@keyframes pulseBreathe {
  0%, 100% {
    opacity: 0.6;
  }
  50% {
    opacity: 1;
  }
}
.pulse-breath {
  animation: pulseBreathe 1.5s ease-in-out infinite;
}

/* 聊天气泡入场动画 */
@keyframes chatEntrance {
  from {
    opacity: 0;
    transform: scale(0.8);
  }
  to {
    opacity: 1;
    transform: scale(1);
  }
}
.chat-entrance {
  animation: chatEntrance 0.4s cubic-bezier(0.34, 1.56, 0.64, 1) forwards;
}

/* 原始 fadeIn 动画 */
@keyframes fadeIn { 
  from { 
    opacity: 0; 
  } 
  to { 
    opacity: 1; 
  } 
}
</style>