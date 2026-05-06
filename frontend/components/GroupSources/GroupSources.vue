<template>
  <view class="container">
    <view class="header">
      <view class="title-row">
        <!-- <Users size="24" color="#16a34a" /> -->
        <MyIcon :name="item.Users.key" :size="24" :color="item.Users.green"></MyIcon>
		<text class="page-title">已连接群组</text>
      </view>
      <text class="page-subtitle">管理 AI 监控来源与数据接入</text>
    </view>

    <view class="stats-grid">
      <view class="stat-card bg-grad-green">
        <text class="stat-num">{{ activeGroups.length }}</text>
        <text class="stat-label">运行中</text>
      </view>
      <view class="stat-card bg-grad-cyan">
        <text class="stat-num">8</text>
        <text class="stat-label">群组总数</text>
      </view>
      <view class="stat-card bg-grad-pink">
        <text class="stat-num">164</text>
        <text class="stat-label">成员总数</text>
      </view>
    </view>

    <view class="btn-add bg-grad-button">
      <!-- <Plus size="20" color="#ffffff" /> -->
      <MyIcon :name="item.Plus.key" :size="20" :color="item.Plus.white"></MyIcon>
	  <text class="btn-add-text">添加新的群组来源</text>
    </view>

    <view class="section">
      <view class="section-header">
        <text class="section-title">实时监控中</text>
        <view class="badge badge-green-light">
          <text class="badge-text-green">{{ activeGroups.length }} 个群组</text>
        </view>
      </view>

      <view v-for="group in activeGroups" :key="String(group.id)" class="group-card">
        <view class="card-padding">
          <view class="card-top">
            <view class="group-icon">
              <text class="emoji-icon">{{ group.icon }}</text>
            </view>
            
            <view class="group-info">
              <text class="group-name">{{ group.name }}</text>
              <view class="tags-row">
                <view class="badge" :class="getPlatformClass(group.platform)">
                  <text class="badge-text">{{ group.platform }}</text>
                </view>
                <text class="member-count">{{ group.members }} 人</text>
              </view>
              <view class="badge" :class="getActivityClass(group.recentActivity)">
                <text class="badge-text">活跃度：{{ group.recentActivity }}</text>
              </view>
            </view>

            <switch 
              :checked="group.monitoringEnabled" 
              color="#16a34a" 
              style="transform: scale(0.8)" 
            />
          </view>

          <view class="inner-stats">
            <view class="stat-col">
              <text class="inner-num">{{ group.messagesPerDay }}</text>
              <text class="inner-label">日均消息</text>
            </view>
            <view class="stat-col">
              <text class="inner-num">{{ group.tasksExtracted }}</text>
              <text class="inner-label">提取任务</text>
            </view>
            <view class="stat-col">
              <view class="trend-row">
                <component :is="getTrendIcon(group.importanceTrend)" size="14" :color="getTrendColor(group.importanceTrend)" />
                <text class="trend-val" :style="{ color: getTrendColor(group.importanceTrend) }">
                  {{ group.trendValue }}
                </text>
              </view>
              <text class="inner-label">趋势</text>
            </view>
          </view>

          <view class="chart-area">
            <view class="chart-header">
              <text class="chart-title">重要性趋势 (近7天)</text>
              <text class="chart-val" :style="{ color: getTrendColor(group.importanceTrend) }">
                {{ group.trendValue }}
              </text>
            </view>
            <view class="chart-bars">
              <view class="bar" style="height: 65%"></view>
              <view class="bar" style="height: 72%"></view>
              <view class="bar" style="height: 68%"></view>
              <view class="bar" style="height: 78%"></view>
              <view class="bar" style="height: 85%"></view>
              <view class="bar" style="height: 82%"></view>
              <view class="bar" style="height: 88%"></view>
            </view>
          </view>

          <view class="actions-row">
            <view class="btn btn-outline flex-1">
              <!-- <Settings size="14" color="#374151" /> -->
              <MyIcon :name="item.settings.key" :size="14" :color="item.settings.black"></MyIcon>
			  <text class="btn-text">配置监控</text>
            </view>
            <view class="btn btn-ghost">
              <!-- <ChevronRight size="16" color="#374151" /> -->
			  <MyIcon :name="item.ChevronRight.key" :size="16" :color="item.ChevronRight.black"></MyIcon>	
			</view>
          </view>
        </view>
      </view>
    </view>

    <view v-if="inactiveGroups.length > 0" class="section">
      <view class="section-header">
        <text class="section-title">已暂停监控</text>
        <view class="badge badge-gray">
          <text class="badge-text-gray">{{ inactiveGroups.length }} 个群组</text>
        </view>
      </view>

      <view v-for="group in inactiveGroups" :key="String(group.id)" class="group-card card-inactive">
        <view class="card-padding">
          <view class="card-top">
            <view class="group-icon bg-gray">
              <text class="emoji-icon">{{ group.icon }}</text>
            </view>
            <view class="group-info">
              <text class="group-name">{{ group.name }}</text>
              <view class="tags-row">
                <view class="badge" :class="getPlatformClass(group.platform)">
                  <text class="badge-text">{{ group.platform }}</text>
                </view>
                <text class="member-count">{{ group.members }} 人</text>
              </view>
            </view>
            <switch :checked="false" color="#16a34a" style="transform: scale(0.8)" />
          </view>
        </view>
      </view>
    </view>

    <view class="card dist-card">
      <text class="card-title">平台分布</text>
      
      <view class="dist-row">
        <view class="dist-label">
          <view class="icon-sm bg-green-100"><text>💬</text></view>
          <text class="dist-name">微信</text>
        </view>
        <view class="dist-bar-wrap">
          <view class="dist-track">
            <view class="dist-fill bg-green" style="width: 50%"></view>
          </view>
          <text class="dist-val">4 个</text>
        </view>
      </view>

      <view class="dist-row">
        <view class="dist-label">
          <view class="icon-sm bg-blue-100"><text>📱</text></view>
          <text class="dist-name">钉钉</text>
        </view>
        <view class="dist-bar-wrap">
          <view class="dist-track">
            <view class="dist-fill bg-blue" style="width: 37.5%"></view>
          </view>
          <text class="dist-val">3 个</text>
        </view>
      </view>

      <view class="dist-row">
        <view class="dist-label">
          <view class="icon-sm bg-purple-100"><text>🐧</text></view>
          <text class="dist-name">QQ</text>
        </view>
        <view class="dist-bar-wrap">
          <view class="dist-track">
            <view class="dist-fill bg-purple" style="width: 12.5%"></view>
          </view>
          <text class="dist-val">1 个</text>
        </view>
      </view>
    </view>

    <view class="info-card">
      <view class="info-inner">
        <!-- <Users size="20" color="#16a34a" style="margin-top: 2px;" /> -->
        <MyIcon :name="item.Users.key" :size="20" :color="item.Users.green" style="margin-top: 2px;"></MyIcon>
		<view class="info-content">
          <text class="info-title">智能群组监控</text>
          <text class="info-desc">AI 会持续分析各群组的重要性趋势，确保您优先处理高价值信息，同时自动过滤无效噪音。</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { computed, reactive } from 'vue';
import { 
  Users, Plus, TrendingUp, TrendingDown, Minus, Settings, ChevronRight 
} from 'lucide-vue-next';
import MyIcon from "../Icon/Icon.vue"

const item = reactive({
	Users:{
		key:"Users",
		green:"#16a34a",
	},
	Plus:{
		key:"Plus",
		white:"	#ffffff",
	},
	settings:{
		key:"settings",
		black:"#374151",
	},
	ChevronRight:{
		key:"ChevronRight",
		black:"#374151",
	}
	
	

})

// 汉化了模拟数据以保证界面美观
const groups = [
  {
    id: '1',
    name: '产品研发组',
    platform: '微信',
    icon: '💼',
    members: 24,
    monitoringEnabled: true,
    importanceTrend: 'up',
    trendValue: '+15%',
    recentActivity: '高',
    messagesPerDay: 89,
    tasksExtracted: 12
  },
  {
    id: '2',
    name: 'UI/UX 设计组',
    platform: '钉钉',
    icon: '🎨',
    members: 12,
    monitoringEnabled: true,
    importanceTrend: 'up',
    trendValue: '+8%',
    recentActivity: '高',
    messagesPerDay: 56,
    tasksExtracted: 8
  },
  {
    id: '3',
    name: '销售与客户成功部',
    platform: 'QQ',
    icon: '📊',
    members: 18,
    monitoringEnabled: true,
    importanceTrend: 'up',
    trendValue: '+22%',
    recentActivity: '中',
    messagesPerDay: 42,
    tasksExtracted: 6
  },
  {
    id: '4',
    name: '市场营销部',
    platform: '微信',
    icon: '📢',
    members: 15,
    monitoringEnabled: true,
    importanceTrend: 'stable',
    trendValue: '0%',
    recentActivity: '中',
    messagesPerDay: 34,
    tasksExtracted: 5
  },
  {
    id: '5',
    name: '工程技术部',
    platform: '钉钉',
    icon: '⚙️',
    members: 32,
    monitoringEnabled: true,
    importanceTrend: 'down',
    trendValue: '-5%',
    recentActivity: '低',
    messagesPerDay: 28,
    tasksExtracted: 3
  },
  {
    id: '6',
    name: '财务部',
    platform: '微信',
    icon: '💰',
    members: 8,
    monitoringEnabled: true,
    importanceTrend: 'up',
    trendValue: '+12%',
    recentActivity: '低',
    messagesPerDay: 15,
    tasksExtracted: 2
  },
  {
    id: '7',
    name: '人事行政部',
    platform: '钉钉',
    icon: '👥',
    members: 10,
    monitoringEnabled: false,
    importanceTrend: 'stable',
    trendValue: '0%',
    recentActivity: '低',
    messagesPerDay: 12,
    tasksExtracted: 1
  },
  {
    id: '8',
    name: '周末活动群',
    platform: '微信',
    icon: '🎉',
    members: 45,
    monitoringEnabled: false,
    importanceTrend: 'stable',
    trendValue: '0%',
    recentActivity: '高',
    messagesPerDay: 156,
    tasksExtracted: 0
  }
];

const activeGroups = computed(() => groups.filter(g => g.monitoringEnabled));
const inactiveGroups = computed(() => groups.filter(g => !g.monitoringEnabled));

// Helpers - 更新了匹配逻辑以适应中文数据
const getPlatformClass = (platform: string) => {
  switch (platform) {
    case '微信': return 'badge-wechat';
    case '钉钉': return 'badge-dingtalk';
    case 'QQ': return 'badge-qq';
    default: return 'badge-gray';
  }
};

const getTrendIcon = (trend: string) => {
  if (trend === 'up') return TrendingUp;
  if (trend === 'down') return TrendingDown;
  return Minus;
};

const getTrendColor = (trend: string) => {
  if (trend === 'up') return '#16a34a';
  if (trend === 'down') return '#dc2626';
  return '#6b7280';
};

const getActivityClass = (activity: string) => {
  if (activity === '高') return 'badge-red-light';
  if (activity === '中') return 'badge-orange-light';
  return 'badge-blue-light';
};
</script>

<style scoped lang="scss">
/* 基础布局 */
.container { padding: 16px; padding-bottom: 100px; }
.bg-gray { background: var(--gray-100); }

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
.bg-grad-green { background: linear-gradient(135deg, var(--green-500), var(--emerald-600)); }
.bg-grad-cyan { background: linear-gradient(135deg, var(--blue-500), var(--cyan-500)); }
.bg-grad-pink { background: linear-gradient(135deg, var(--purple-500), var(--pink-500)); }

.stat-num { font-size: 24px; font-weight: 600; margin-bottom: 4px; display: block; }
.stat-label { font-size: 12px; opacity: 0.8; }

/* Add Button */
.btn-add {
  width: 100%; padding: 12px; margin-bottom: 16px;
  background: linear-gradient(to right, var(--blue-600), var(--purple-600));
  border-radius: 12px; display: flex; align-items: center; justify-content: center; gap: 8px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
}
.btn-add:active { opacity: 0.9; }
.btn-add-text { color: white; font-weight: 500; font-size: 14px; }

/* Section */
.section { margin-bottom: 16px; }
.section-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.section-title { font-size: 16px; font-weight: 600; color: var(--gray-900); }

/* Group Card */
.group-card { 
  background: white; border-radius: 16px; margin-bottom: 12px; 
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); overflow: hidden;
}
.card-inactive { opacity: 0.6; }
.card-padding { padding: 16px; }

.card-top { display: flex; gap: 12px; align-items: flex-start; margin-bottom: 12px; }
.group-icon { 
  width: 48px; height: 48px; background: linear-gradient(135deg, var(--gray-100), var(--gray-200));
  border-radius: 12px; display: flex; align-items: center; justify-content: center;
}
.emoji-icon { font-size: 24px; }
.group-info { flex: 1; min-width: 0; }
.group-name { font-size: 16px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.tags-row { display: flex; align-items: center; gap: 8px; margin-bottom: 8px; }
.member-count { font-size: 12px; color: var(--gray-500); }

/* Badges */
.badge { padding: 2px 8px; border-radius: 9999px; border: 1px solid transparent; width: fit-content;}
.badge-text { font-size: 12px; font-weight: 500; }
.badge-wechat { background: var(--green-50); color: var(--green-700); }
.badge-dingtalk { background: var(--blue-50); color: var(--blue-700); }
.badge-qq { background: var(--purple-50); color: var(--purple-700); }
.badge-gray { background: var(--gray-100); color: var(--gray-700); }

.badge-red-light { background: var(--red-50); color: var(--red-700); }
.badge-orange-light { background: var(--orange-50); color: var(--orange-700); }
.badge-blue-light { background: var(--blue-50); color: var(--blue-700); }
.badge-green-light { background: var(--green-50); color: var(--green-700); }
.badge-text-green { font-size: 12px; color: var(--green-700); font-weight: 500; }
.badge-text-gray { font-size: 12px; color: var(--gray-700); font-weight: 500; }

/* Inner Stats */
.inner-stats { 
  display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; 
  background: var(--gray-50); padding: 12px; border-radius: 12px; margin-bottom: 12px;
}
.stat-col { display: flex; flex-direction: column; align-items: center; }
.inner-num { font-size: 18px; font-weight: 600; color: var(--gray-900); }
.inner-label { font-size: 12px; color: var(--gray-600); }
.trend-row { display: flex; align-items: center; gap: 2px; }
.trend-val { font-size: 18px; font-weight: 600; }

/* Chart Area */
.chart-area { margin-bottom: 12px; }
.chart-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.chart-title { font-size: 12px; color: var(--gray-600); }
.chart-val { font-size: 12px; font-weight: 500; }
.chart-bars { height: 48px; display: flex; align-items: flex-end; gap: 4px; }
.bar { 
  flex: 1; background: linear-gradient(to top, var(--blue-500), var(--purple-500)); 
  border-top-left-radius: 4px; border-top-right-radius: 4px;
}

/* Actions */
.actions-row { display: flex; gap: 8px; }
.btn { 
  display: flex; align-items: center; justify-content: center; gap: 6px;
  padding: 8px 12px; border-radius: 8px;
}
.btn-outline { border: 1px solid var(--gray-200); background: white; }
.btn-ghost { background: transparent; }
.btn-text { font-size: 12px; color: var(--gray-700); font-weight: 500; }

/* Distribution Card */
.dist-card { 
  padding: 16px; background: linear-gradient(135deg, var(--blue-50), var(--purple-50));
  border: 1px solid var(--blue-100); border-radius: 16px; margin-bottom: 16px;
}
.card-title { font-size: 16px; font-weight: 600; color: var(--gray-900); margin-bottom: 12px; display: block; }
.dist-row { display: flex; align-items: center; justify-content: space-between; margin-bottom: 12px; }
.dist-label { display: flex; align-items: center; gap: 8px; width: 100px; }
.icon-sm { 
  width: 32px; height: 32px; border-radius: 8px; 
  display: flex; align-items: center; justify-content: center; font-size: 14px;
}
.bg-green-100 { background: var(--green-100); }
.bg-blue-100 { background: var(--blue-100); }
.bg-purple-100 { background: var(--purple-100); }
.dist-name { font-size: 14px; color: var(--gray-700); }

.dist-bar-wrap { flex: 1; display: flex; align-items: center; gap: 8px; }
.dist-track { flex: 1; height: 8px; background: var(--gray-200); border-radius: 9999px; overflow: hidden; }
.dist-fill { height: 100%; border-radius: 9999px; }
.bg-green { background: var(--green-500); }
.bg-blue { background: var(--blue-500); }
.bg-purple { background: var(--purple-500); }
.dist-val { font-size: 12px; color: var(--gray-600); width: 60px; text-align: right; }

/* Info Card */
.info-card {
  padding: 16px;
  background: linear-gradient(to right, var(--green-50), var(--emerald-50));
  border: 1px solid var(--green-100);
  border-radius: 16px;
}
.info-inner { display: flex; gap: 12px; align-items: flex-start; }
.info-content { flex: 1; }
.info-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.info-desc { font-size: 13px; color: var(--gray-700); line-height: 1.4; }
</style>