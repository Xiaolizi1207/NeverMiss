<template>
  <view class="container">
    <view class="header">
      <view class="title-row">
        <Sparkles class="title-icon" size="24" />
        <text class="page-title">AI 智能洞察中心</text>
      </view>
      <text class="page-subtitle">群聊关键信息智能提取</text>
    </view>

    <view class="stats-grid">
      <view class="stat-card bg-grad-purple">
        <text class="stat-num">8</text>
        <text class="stat-label">今日洞察</text>
      </view>
      <view class="stat-card bg-grad-red">
        <text class="stat-num">3</text>
        <text class="stat-label">高优先级</text>
      </view>
      <view class="stat-card bg-grad-blue">
        <text class="stat-num">247</text>
        <text class="stat-label">已分析消息</text>
      </view>
    </view>

    <scroll-view scroll-x="true" class="filter-scroll" :show-scrollbar="false">
      <view class="filter-row">
        <view class="chip chip-active"><text class="chip-text-active">全部</text></view>
        <view class="chip chip-outline"><text class="chip-text">截止日期</text></view>
        <view class="chip chip-outline"><text class="chip-text">任务</text></view>
        <view class="chip chip-outline"><text class="chip-text">日程/会议</text></view>
        <view class="chip chip-outline"><text class="chip-text">文件</text></view>
        <view class="chip chip-outline"><text class="chip-text">紧急</text></view>
      </view>
    </scroll-view>

    <view class="timeline-section">
      <text class="section-heading">今日动态</text>
      
      <view v-for="(insight, index) in insights" :key="insight.id" class="insight-card">
        <view class="card-padding">
          <view class="card-top">
            <view class="icon-square" :class="getImportanceGradientClass(insight.importanceScore)">
              <component :is="getTaskTypeIcon(insight.taskType)" size="16" color="#ffffff" />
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
                  <Clock size="14" color="#6b7280" />
                  <text class="meta-val">{{ insight.time }}</text>
                </view>
                <view class="meta-item">
                  <MessageSquare size="14" color="#6b7280" />
                  <text class="meta-val">{{ insight.relatedMessages }} 条消息</text>
                </view>
                <view v-if="insight.attachments > 0" class="meta-item">
                  <Paperclip size="14" color="#6b7280" />
                  <text class="meta-val">{{ insight.attachments }} 个文件</text>
                </view>
              </view>

              <view class="group-row">
                <view class="platform-badge" :class="getPlatformClass(insight.platform)">
                  <text class="platform-text">{{ getPlatformName(insight.platform) }}</text>
                </view>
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
              <Sparkles size="16" color="#9333ea" />
              <text class="btn-label">AI 智能分析详情</text>
            </view>
            <component 
              :is="expandedInsights.includes(insight.id) ? ChevronUp : ChevronDown" 
              size="16" 
              color="#9333ea" 
            />
          </view>

          <view v-if="expandedInsights.includes(insight.id)" class="reasoning-box">
            <view class="reasoning-inner">
              <Sparkles class="reasoning-icon" size="16" color="#9333ea" />
              <view class="reasoning-text-col">
                <text class="reasoning-title">推荐理由:</text>
                <text class="reasoning-body">{{ insight.aiReasoning }}</text>
              </view>
            </view>
          </view>
        </view>

        <view class="card-footer">
          <view class="action-btn btn-outline">
            <text class="btn-outline-text">查看原文上下文</text>
          </view>
          <view class="action-btn btn-primary">
            <text class="btn-primary-text">标记为已处理</text>
          </view>
        </view>
      </view>
    </view>

    <view class="load-more-btn">
      <text class="load-more-text">加载更多历史记录</text>
    </view>

    <view class="info-card">
      <view class="info-inner">
        <Sparkles size="20" color="#9333ea" style="margin-top: 2px;" />
        <view class="info-content">
          <text class="info-title">智能过滤已开启</text>
          <text class="info-desc">AI 已自动为您提取群聊关键信息，并过滤了无关的闲聊内容。</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { ref } from 'vue';
import { 
  Sparkles, ChevronDown, ChevronUp, AlertCircle, FileText, 
  Calendar, TrendingUp, Clock, MessageSquare, Paperclip 
} from 'lucide-vue-next';

// State
const expandedInsights = ref<string[]>([]);

// Data - 这里将模拟数据翻译成了中文，使其预览更真实
const insights = [
  {
    id: '1',
    extractedPhrase: 'PR #456 代码评审需在下午 2 点部署前完成批准',
    taskType: 'Deadline',
    time: '8:45 AM',
    group: '产品研发组',
    platform: 'WeChat',
    importanceScore: 95,
    tags: ['截止', '紧急', '任务'],
    aiReasoning: '检测到具有明确截止日期的时间敏感请求。多个团队成员被提及作为阻塞点。高紧急度指标："需要"、"之前"、具体时间约束。',
    attachments: 0,
    relatedMessages: 12
  },
  {
    id: '2',
    extractedPhrase: '最终设计稿已就绪 - 分享了 3 个 Figma 文件',
    taskType: 'Task',
    time: '9:12 AM',
    group: 'UI/UX 设计组',
    platform: 'DingTalk',
    importanceScore: 88,
    tags: ['任务', '含文件', '待评审'],
    aiReasoning: '检测到文件分享及行动请求。设计组长明确提到需要您的评审。文件标记为"最终版"，暗示处于完成阶段。',
    attachments: 3,
    relatedMessages: 8
  },
  {
    id: '3',
    extractedPhrase: '客户会议安排 - 今天下午 3:00，需准备演示文稿',
    taskType: 'Event',
    time: '9:28 AM',
    group: '销售与客户成功部',
    platform: 'QQ',
    importanceScore: 92,
    tags: ['会议', '加急', '截止'],
    aiReasoning: '检测到当天的日历事件。经理要求准备相关材料。客户名称显示为高价值账户。',
    attachments: 1,
    relatedMessages: 15
  },
  {
    id: '4',
    extractedPhrase: '发布活动的营销文案需在周三前确认',
    taskType: 'Deadline',
    time: '10:05 AM',
    group: '市场营销部',
    platform: 'WeChat',
    importanceScore: 78,
    tags: ['截止', '任务'],
    aiReasoning: '具有明确日期参考的多日截止期限。关联到大型项目（产品发布）。多个相关方正在等待批准。',
    attachments: 2,
    relatedMessages: 6
  },
  {
    id: '5',
    extractedPhrase: '后端变更已部署，需要更新 API 文档',
    taskType: 'Task',
    time: '11:20 AM',
    group: '工程技术组',
    platform: 'DingTalk',
    importanceScore: 72,
    tags: ['任务', '文档'],
    aiReasoning: '识别到技术依赖关系。提到代码部署，暗示文档现已过时。开发人员专门 @ 了您。',
    attachments: 1,
    relatedMessages: 4
  },
  {
    id: '6',
    extractedPhrase: '每周团队复盘会改至周四下午 2 点',
    taskType: 'Event',
    time: '11:45 AM',
    group: '产品研发组',
    platform: 'WeChat',
    importanceScore: 65,
    tags: ['会议', '日程变更'],
    aiReasoning: '日程变更通知。检测到周期性会议模式。经理在后续消息中确认了新时间。',
    attachments: 0,
    relatedMessages: 5
  },
  {
    id: '7',
    extractedPhrase: 'Q1 预算提案需在周五前审核',
    taskType: 'Deadline',
    time: '1:30 PM',
    group: '财务部',
    platform: 'WeChat',
    importanceScore: 80,
    tags: ['截止', '含文件'],
    aiReasoning: '需要批准的财务文件。部门负责人明确请求您的签字。周五截止日期提供了一定的缓冲时间。',
    attachments: 1,
    relatedMessages: 3
  },
  {
    id: '8',
    extractedPhrase: '客户反馈会议中的新功能需求汇总',
    taskType: 'Task',
    time: '2:15 PM',
    group: '产品组',
    platform: 'DingTalk',
    importanceScore: 70,
    tags: ['任务', '需求'],
    aiReasoning: '检测到信息收集行为。从客户会议中整理了多个功能建议。产品经理询问优先级排序。',
    attachments: 0,
    relatedMessages: 9
  }
];

// Logic
const toggleInsight = (id: string) => {
  if (expandedInsights.value.includes(id)) {
    expandedInsights.value = expandedInsights.value.filter(i => i !== id);
  } else {
    expandedInsights.value.push(id);
  }
};

const getTaskTypeIcon = (type: string) => {
  switch (type) {
    case 'Deadline': return AlertCircle;
    case 'Task': return FileText;
    case 'Event': return Calendar;
    default: return TrendingUp;
  }
};

// Helper: Return class name for gradient
const getImportanceGradientClass = (score: number) => {
  if (score >= 90) return 'bg-grad-red';
  if (score >= 80) return 'bg-grad-orange';
  if (score >= 70) return 'bg-grad-blue';
  return 'bg-grad-gray';
};

// Helper: Return class name for platform style
const getPlatformClass = (platform: string) => {
  switch (platform) {
    case 'WeChat': return 'badge-wechat';
    case 'DingTalk': return 'badge-dingtalk';
    case 'QQ': return 'badge-qq';
    default: return 'badge-gray';
  }
};

// 新增 Helper: 用于前端显示中文平台名，保持数据层仍为英文Key
const getPlatformName = (platform: string) => {
  switch (platform) {
    case 'WeChat': return '微信';
    case 'DingTalk': return '钉钉';
    case 'QQ': return 'QQ';
    default: return platform;
  }
};
</script>

<style scoped lang="scss">
/* 布局容器 */
.container {
  padding: 16px;
  padding-bottom: 100px;
}

/* Header */
.header { 
	padding-top: 16px; margin-bottom: 16px; 
	}
.title-row { 
	display: flex; align-items: center; gap: 8px; margin-bottom: 4px; 
}
.title-icon { 
	color: var(--purple-600);
	 }
.page-title { 
	font-size: 20px; font-weight: 600; color: var(--gray-900); 
	}
.page-subtitle { 
	font-size: 14px; color: var(--gray-600); margin-left: 32px; }

/* Stats Grid (使用 flex 模拟 grid) */
.stats-grid {
  display: flex;
  justify-content: space-between;
  gap: 12px;
  margin-bottom: 16px;
}
.stat-card {
  flex: 1;
  padding: 12px;
  border-radius: 16px;
  display: flex;
  flex-direction: column;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
  overflow: hidden;
}
.bg-grad-purple { background: linear-gradient(135deg, var(--purple-500), var(--indigo-600)); }
.bg-grad-red { background: linear-gradient(135deg, var(--red-500), var(--orange-500)); }
.bg-grad-blue { background: linear-gradient(135deg, var(--blue-500), var(--cyan-500)); }

.stat-num { font-size: 24px; font-weight: 600; color: white; margin-bottom: 4px; }
.stat-label { font-size: 12px; color: rgba(255,255,255,0.9); } /* 增加了一点透明度以适配中文 */

/* Filter Scroll */
.filter-scroll { width: 100%; white-space: nowrap; margin-bottom: 16px; }
.filter-row { display: flex; gap: 8px; padding-bottom: 4px; }
.chip { padding: 6px 12px; border-radius: 20%; border: 1px solid transparent; }
.chip-active { background: var(--purple-100); border-color: transparent; }
.chip-outline {  border-color: var(--gray-200); background: transparent; }
.chip-text-active { color: var(--purple-700); font-size: 12px; font-weight: 500; }
.chip-text { color: var(--gray-700); font-size: 12px; font-weight: 500; }

/* Timeline Section */
.timeline-section { margin-bottom: 16px; }
.section-heading { font-size: 16px; font-weight: 600; color: var(--gray-900); margin-bottom: 12px; display: block; }

.insight-card {
  background: white;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
  margin-bottom: 16px;
  overflow: hidden;
}
.card-padding { padding: 16px; }

/* Insight Content */
.card-top { display: flex; align-items: flex-start; gap: 12px; margin-bottom: 12px; }
.icon-square {
  width: 40px; height: 40px; border-radius: 12px;
  display: flex; align-items: center; justify-content: center; flex-shrink: 0;
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
/* Importance Gradients */
.bg-grad-red { background: linear-gradient(135deg, var(--red-500), var(--orange-500)); }
.bg-grad-orange { background: linear-gradient(135deg, var(--orange-400), var(--yellow-500)); }
.bg-grad-blue { background: linear-gradient(135deg, var(--blue-500), var(--indigo-500)); }
.bg-grad-gray { background: linear-gradient(135deg, var(--gray-400), var(--gray-500)); }

.card-body { flex: 1; min-width: 0; }
.tags-list { display: flex; gap: 8px; margin-bottom: 8px; flex-wrap: wrap; }
.tag-outline { border: 1px solid var(--gray-200); border-radius: 4px; padding: 2px 8px; }
.tag-text { font-size: 12px; color: var(--gray-700); }

.insight-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 8px; line-height: 1.4; display: block; }

.meta-row { display: flex; align-items: center; gap: 12px; margin-bottom: 8px; }
.meta-item { display: flex; align-items: center; gap: 4px; }
.meta-val { font-size: 12px; color: var(--gray-500); }

.group-row { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.platform-badge { padding: 2px 8px; border-radius: 4px; border: 1px solid; }
.platform-text { font-size: 12px; font-weight: 500; }
/* Platform Colors */
.badge-wechat { background: var(--green-50); border-color: var(--green-100); color: var(--green-700); }
.badge-dingtalk { background: var(--blue-50); border-color: var(--blue-100); color: var(--blue-700); }
.badge-qq { background: var(--purple-50); border-color: var(--purple-100); color: var(--purple-700); }
.badge-gray { background: var(--gray-50); border-color: var(--gray-200); color: var(--gray-700); }

.group-name { font-size: 13px; color: var(--gray-600); }

.score-row { display: flex; align-items: center; gap: 8px; }
.score-label { font-size: 12px; color: var(--gray-500); }
.progress-track { flex: 1; height: 8px; background: var(--gray-100); border-radius: 9999px; overflow: hidden; max-width: 120px; }
.progress-fill { height: 100%; border-radius: 9999px; }
.score-val { font-size: 12px; font-weight: 600; color: var(--gray-700); }

/* Reasoning Section */
.reasoning-btn {
  display: flex; justify-content: space-between; align-items: center;
  padding: 8px 0; border-top: 1px solid transparent;
}
.reasoning-btn:active { opacity: 0.7; }
.btn-content { display: flex; align-items: center; gap: 6px; }
.btn-label { font-size: 13px; color: var(--purple-600); font-weight: 500; }

.reasoning-box {
  margin-top: 12px; padding: 12px;
  background: linear-gradient(135deg, var(--purple-50), var(--indigo-50));
  border: 1px solid var(--purple-100);
  border-radius: 12px;
}
.reasoning-inner { display: flex; align-items: flex-start; gap: 8px; }
.reasoning-text-col { flex: 1; }
.reasoning-title { font-size: 12px; color: var(--purple-900); margin-bottom: 4px; display: block; font-weight: 600; }
.reasoning-body { font-size: 13px; color: var(--gray-700); line-height: 1.5; }

/* Footer Actions */
.card-footer {
  padding: 12px 16px;
  background: var(--gray-50);
  border-top: 1px solid var(--gray-100);
  display: flex; gap: 8px;
}
.action-btn { flex: 1; padding: 8px; border-radius: 6px; display: flex; justify-content: center; align-items: center; }
.btn-outline { border: 1px solid var(--gray-200); background: white; }
.btn-outline-text { font-size: 12px; color: var(--gray-700); font-weight: 500; }
.btn-primary { background: var(--blue-600); }
.btn-primary-text { font-size: 12px; color: white; font-weight: 500; }

/* Load More */
.load-more-btn {
  width: 100%; padding: 12px;
  border: 1px solid var(--gray-200); border-radius: 8px;
  display: flex; justify-content: center; align-items: center;
  background: white; margin-bottom: 16px;
}
.load-more-text { font-size: 14px; color: var(--gray-700); font-weight: 500; }

/* Info Card */
.info-card {
  padding: 16px;
  background: linear-gradient(to right, var(--purple-50), var(--blue-50));
  border: 1px solid var(--purple-100);
  border-radius: 16px;
}
.info-inner { display: flex; gap: 12px; align-items: flex-start; }
.info-content { flex: 1; }
.info-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.info-desc { font-size: 13px; color: var(--gray-700); line-height: 1.4; }
</style>