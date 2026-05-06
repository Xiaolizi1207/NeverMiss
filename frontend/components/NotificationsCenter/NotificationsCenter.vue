<template>
  <view class="container">
    <view class="header">
      <view class="title-row">
        <!-- <Bell size="24" color="#dc2626" /> -->
        <MyIcon :name="item.Bell.key" :color="item.Bell.red" :size="24"></MyIcon>
		<text class="page-title">消息通知</text>
      </view>
      <text class="page-subtitle">AI 智能提醒助手</text>
    </view>

    <view class="stats-card bg-grad-red-orange">
      <view class="stats-top">
        <view>
          <text class="stats-label">待处理提醒</text>
          <text class="stats-big-num">13</text>
        </view>
        <view class="icon-circle-large">
          <!-- <Bell size="28" color="#ffffff" /> -->
		  <MyIcon :name="item.Bell.key" :color="item.Bell.white" :size="28"></MyIcon>
        </view>
      </view>
      <view class="stats-grid">
        <view class="stat-item">
          <text class="stat-num">3</text>
          <text class="stat-desc">紧急</text>
        </view>
        <view class="stat-item">
          <text class="stat-num">3</text>
          <text class="stat-desc">本周</text>
        </view>
        <view class="stat-item">
          <text class="stat-num">4</text>
          <text class="stat-desc">AI 捕获</text>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-header">
        <view class="header-left">
          <!-- <AlertCircle size="20" color="#dc2626" /> -->
          <MyIcon :name="item.AlertCircle.key" :color="item.AlertCircle.red" :size="20"></MyIcon>
		  <text class="section-title">今日紧急</text>
        </view>
        <view class="badge badge-red pulse">
          <text class="badge-text-red">{{ notifications.urgentToday.length }} 条提醒</text>
        </view>
      </view>

      <view v-for="item in notifications.urgentToday" :key="String(item.id)" class="noti-card border-l-red">
        <view class="card-body">
          <view class="icon-box" :class="getPriorityGradient(item.priority)">
            <component :is="item.icon" size="20" color="#ffffff" />
          </view>
          <view class="content-box">
			<text class="item-title">{{ item.title }}</text>
            <text class="item-desc">{{ item.description }}</text>
            <view class="meta-row">
              <view class="meta-item">
                <!-- <Clock size="12" color="#6b7280" /> -->
                <MyIcon :name="item.Clock.key" :color="item.Clock.black" :size="12"></MyIcon>
				<text class="meta-text">{{ item.time }}</text>
              </view>
              <text class="meta-dot">•</text>
			  <!-- <MyIcon :name="item.Clock.key" :size="12" :color="item.Clock.black"></MyIcon> -->
              <text class="meta-text">{{ item.source }}</text>
			  <!-- <view class="meta-item"> -->
				<!-- <MyIcon :name="item.Clock.key" :size="12" :color="item.Clock.black"></MyIcon> -->
				<!-- <text class="meta-text">{{ item.source }}</text>	 -->
			  <!-- </view> -->
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-header">
        <view class="header-left">
          <!-- <Calendar size="20" color="#2563eb" /> -->
          <MyIcon :name="item.Calendar.key" :color="item.Calendar.blue" :size="20"></MyIcon>
		  <text class="section-title">本周待办</text>
        </view>
        <view class="badge badge-gray">
          <text class="badge-text-gray">{{ notifications.dueThisWeek.length }} 项任务</text>
        </view>
      </view>

      <view v-for="item in notifications.dueThisWeek" :key="String(item.id)" class="noti-card border-l-blue">
        <view class="card-body">
          <view class="icon-box" :class="getPriorityGradient(item.priority)">
            <component :is="item.icon" size="20" color="#ffffff" />
          </view>
          <view class="content-box">
            <text class="item-title">{{ item.title }}</text>
            <text class="item-desc">{{ item.description }}</text>
            <view class="meta-row">
              <view class="meta-item">
                <!-- <Clock size="12" color="#6b7280" /> -->
                 <MyIcon :name="item.Clock.key" :color="item.Clock.black" :size="12"></MyIcon>
				<text class="meta-text">{{ item.time }}</text>
              </view>
              <text class="meta-dot">•</text>
              <text class="meta-text">{{ item.source }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="section">
      <view class="section-header">
        <view class="header-left">
          <!-- <Sparkles size="20" color="#9333ea" /> -->
          <MyIcon :name="item.Sparkles.key" :size="20" :color="item.Sparkles.purple"></MyIcon>
		  <text class="section-title">AI 智能识别</text>
        </view>
        <view class="badge badge-purple">
          <text class="badge-text-purple">{{ notifications.aiDetected.length }} 条洞察</text>
        </view>
      </view>

      <view v-for="item in notifications.aiDetected" :key="String(item.id)" class="noti-card border-l-purple">
        <view class="card-body">
          <view class="icon-box" :class="getPriorityGradient(item.priority)">
            <component :is="item.icon" size="20" color="#ffffff" />
          </view>
          <view class="content-box">
            <text class="item-title">{{ item.title }}</text>
            <text class="item-desc">{{ item.description }}</text>
            <view class="meta-row">
              <view class="meta-item">
                <!-- <Clock size="12" color="#6b7280" /> -->
                <MyIcon :name="item.Clock.key" :color="item.Clock.black" :size="12"></MyIcon>
				<text class="meta-text">{{ item.time }}</text>
              </view>
              <text class="meta-dot">•</text>
              <text class="meta-text">{{ item.source }}</text>
            </view>
          </view>
        </view>
      </view>
    </view>

    <view class="card toggle-card">
      <text class="toggle-label">筛选时间范围</text>
      <view class="toggle-row">
        <view class="badge badge-blue-solid"><text class="badge-text-white">今天</text></view>
        <view class="badge badge-outline"><text class="badge-text-gray">本周</text></view>
        <view class="badge badge-outline"><text class="badge-text-gray">全部</text></view>
      </view>
    </view>

    <view class="info-card">
      <view class="info-inner">
        <!-- <Sparkles size="20" color="#9333ea" style="margin-top: 2px;" /> -->
        <MyIcon :name="item.Sparkles.key" :size="20" :color="item.Sparkles.purple"></MyIcon>
		<view class="info-content">
          <text class="info-title">智能通知机制</text>
          <text class="info-desc">AI 会持续分析消息模式，仅针对重要事件和截止日期发送通知，减少干扰。</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { 
  Bell, AlertCircle, Clock, Calendar, Sparkles, CheckCircle, FileText 
} from 'lucide-vue-next';
import MyIcon from "../Icon/Icon.vue"
import { reactive } from 'vue';

const item = reactive({
	Bell:{
		key:"Bell",
		red:"#dc2626",
		white:"#ffffff",
	},
	AlertCircle:{
		key:"AlertCircle",
		red:"#dc2626",
	},
	Clock:{
		key:"Clock",
		black:"#6b7280",
	},
	Calendar:{
		key:"Calendar",
		blue:"#2563eb",
	},
	Sparkles:{
		key:"Sparkles",
		purple:"#9333ea",
	}
	
})

// 汉化了模拟数据，使界面看起来更真实
const notifications = {
  urgentToday: [
    {
      id: '1',
      icon: AlertCircle,
      title: '代码评审即将截止',
      description: 'PR #456 需在下午 2 点发版前完成审批',
      time: '11:45',
      source: '微信: 产品研发组',
      priority: 'critical'
    },
    {
      id: '2',
      icon: Clock,
      title: '客户会议即将开始',
      description: '请准备好演示材料，会议于 15:00 开始',
      time: '12:30',
      source: 'QQ: 销售部',
      priority: 'high'
    },
    {
      id: '3',
      icon: FileText,
      title: '设计稿需今日确认',
      description: '最终视觉稿等待您的审核',
      time: '13:15',
      source: '钉钉: 设计团队',
      priority: 'high'
    }
  ],
  dueThisWeek: [
    {
      id: '4',
      icon: Calendar,
      title: '营销文案审批 - 周三',
      description: '发布会宣传物料需要签字确认',
      time: '截止 11月19日',
      source: '微信: 市场部',
      priority: 'medium'
    },
    {
      id: '5',
      icon: Calendar,
      title: '产品发布 - 周五',
      description: 'v2.0 版本计划于 11月21日 上线',
      time: '截止 11月21日',
      source: '钉钉: 产品组',
      priority: 'medium'
    },
    {
      id: '6',
      icon: FileText,
      title: 'Q1 预算提案评审',
      description: '需要在周五下班前完成审批',
      time: '截止 11月21日',
      source: '微信: 财务部',
      priority: 'medium'
    }
  ],
  aiDetected: [
    {
      id: '7',
      icon: Sparkles,
      title: '检测到新任务：API 文档',
      description: 'AI 从工程群讨论中识别出的待办事项',
      time: '14:20',
      source: '钉钉: 工程技术部',
      priority: 'info'
    },
    {
      id: '8',
      icon: Sparkles,
      title: '日程变更：周会改期',
      description: '每周例会已调整至周四下午 2 点',
      time: '14:45',
      source: '微信: 产品组',
      priority: 'info'
    },
    {
      id: '9',
      icon: Sparkles,
      title: '来自客户的重要反馈',
      description: 'AI 在销售群中检测到高优先级反馈',
      time: '15:10',
      source: 'QQ: 销售部',
      priority: 'info'
    },
    {
      id: '10',
      icon: CheckCircle,
      title: '日报已生成',
      description: '您的晨间简报已准备就绪，点击查看',
      time: '09:00',
      source: 'AI 助手',
      priority: 'success'
    }
  ]
};

// Helper function to return gradient class
const getPriorityGradient = (priority: string) => {
  switch (priority) {
    case 'critical': return 'bg-grad-critical';
    case 'high': return 'bg-grad-high';
    case 'medium': return 'bg-grad-medium';
    case 'info': return 'bg-grad-info';
    case 'success': return 'bg-grad-success';
    default: return 'bg-grad-gray';
  }
};
</script>

<style scoped lang="scss">
/* 基础布局 */
.container { padding: 16px; padding-bottom: 100px; }

/* Header */
.header { padding-top: 16px; margin-bottom: 16px; }
.title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.page-title { font-size: 20px; font-weight: 600; color: var(--gray-900); }
.page-subtitle { font-size: 14px; color: var(--gray-600); margin-left: 32px; }

/* Stats Card */
.stats-card { 
  padding: 16px; border-radius: 16px; color: white; margin-bottom: 16px;
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1);
}
.bg-grad-red-orange { background: linear-gradient(to right, var(--red-500), var(--orange-500)); }

.stats-top { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.stats-label { font-size: 12px; opacity: 0.9; margin-bottom: 2px; display: block;}
.stats-big-num { font-size: 30px; font-weight: bold; line-height: 1; }
.icon-circle-large { 
  width: 56px; height: 56px; background: rgba(255,255,255,0.2); 
  border-radius: 16px; display: flex; align-items: center; justify-content: center; backdrop-filter: blur(4px);
}

.stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
.stat-item { text-align: center; }
.stat-num { font-size: 20px; font-weight: 600; display: block; margin-bottom: 2px;}
.stat-desc { font-size: 12px; opacity: 0.8; }

/* Section Layout */
.section { margin-bottom: 16px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.header-left { display: flex; align-items: center; gap: 8px; }
.section-title { font-size: 16px; font-weight: 600; color: var(--gray-900); }

/* Notification Card */
.noti-card { 
  background: white; border-radius: 16px; padding: 16px; margin-bottom: 12px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); 
  border-left: 4px solid transparent;
  /* 根据类型改变背景色微调 */
}
.border-l-red { border-left-color: var(--red-500); background: var(--red-50); border: 1px solid var(--red-100); border-left-width: 4px; }
.border-l-blue { border-left-color: var(--blue-500); background: var(--blue-50); border: 1px solid var(--blue-100); border-left-width: 4px; }
.border-l-purple { border-left-color: var(--purple-500); background: var(--purple-50); border: 1px solid var(--purple-100); border-left-width: 4px; }

.card-body { display: flex; gap: 12px; align-items: flex-start; }
.icon-box { 
  width: 40px; height: 40px; border-radius: 12px; flex-shrink: 0;
  display: flex; align-items: center; justify-content: center; 
  box-shadow: 0 2px 4px rgba(0,0,0,0.1);
}
/* Gradients for Icons */
.bg-grad-critical { background: linear-gradient(135deg, var(--red-500), var(--orange-500)); }
.bg-grad-high { background: linear-gradient(135deg, var(--orange-500), var(--yellow-500)); }
.bg-grad-medium { background: linear-gradient(135deg, var(--blue-500), var(--indigo-500)); }
.bg-grad-info { background: linear-gradient(135deg, var(--purple-500), var(--pink-500)); }
.bg-grad-success { background: linear-gradient(135deg, var(--green-500), var(--emerald-500)); }

.content-box { flex: 1; min-width: 0; }
.item-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.item-desc { font-size: 13px; color: var(--gray-700); margin-bottom: 8px; display: block; line-height: 1.4; }

.meta-row { display: flex; align-items: center; gap: 6px; }
.meta-item { display: flex; align-items: center; gap: 4px; }
.meta-text { font-size: 12px; color: var(--gray-500); }
.meta-dot { font-size: 12px; color: var(--gray-400); }

// .task-meta{display: flex; align-items: center; gap: 4px; margin-bottom: 8px; }

/* Badges */
.badge { padding: 2px 8px; border-radius: 9999px; border: 1px solid transparent; }
.badge-red { background: var(--red-100); }
.badge-text-red { color: var(--red-700); font-size: 12px; font-weight: 500; }
.badge-purple { background: var(--purple-100); }
.badge-text-purple { color: var(--purple-700); font-size: 12px; font-weight: 500; }
.badge-gray { background: var(--gray-100); }
.badge-text-gray { color: var(--gray-600); font-size: 12px; font-weight: 500; }

/* Animation Class */
.pulse {
  animation: pulse-animation 2s infinite;
}
@keyframes pulse-animation {
  0% { opacity: 1; }
  50% { opacity: 0.6; }
  100% { opacity: 1; }
}

/* Toggle Card */
.card { background: white; border-radius: 16px; padding: 16px; box-shadow: 0 2px 4px rgba(0,0,0,0.05); margin-bottom: 16px; }
.toggle-card { text-align: center; }
.toggle-label { font-size: 13px; color: var(--gray-600); margin-bottom: 8px; display: block; }
.toggle-row { display: flex; justify-content: center; gap: 8px; }
.badge-blue-solid { background: var(--blue-600); }
.badge-text-white { color: white; font-size: 12px; font-weight: 500; }
.badge-outline { border: 1px solid var(--gray-200); background: transparent; }

/* Info Card */
.info-card {
  padding: 16px;
  background: linear-gradient(to right, var(--purple-50), var(--pink-50));
  border: 1px solid var(--purple-200);
  border-radius: 16px;
}
.info-inner { display: flex; gap: 12px; align-items: flex-start; }
.info-content { flex: 1; }
.info-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.info-desc { font-size: 13px; color: var(--gray-700); line-height: 1.4; }
</style>