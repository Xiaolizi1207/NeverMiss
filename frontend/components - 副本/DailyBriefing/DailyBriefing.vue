<template>
  <view class="container">
    <view class="header">
      <view class="header-content">
        <view>
          <text class="title">每日简报</text>
          <text class="subtitle">2025年11月17日 星期一</text>
        </view>
        <view class="icon-box header-icon">
          <MyIcon :name="item.insights.key" :color="item.insights.white" :size="24" />
        </view>
      </view>
    </view>

    <view class="card ai-card">
      <view class="blob blob-1"></view>
      <view class="blob blob-2"></view>
      
      <view class="card-content">
        <view class="card-header">
          <view class="icon-sm-box">
            <MyIcon :name="item.insights.key" :color="item.insights.white" :size="16" />
          </view>
          <view class="header-text">
            <text class="card-title">AI 每日总结</text>
            <view class="meta-row">
              <MyIcon :name="item.clock.key" :size="12" :color="item.clock.white" />
              <text class="meta-text">生成于 09:00</text>
              <text class="meta-dot">•</text>
              <view class="flex-row">
                <MyIcon :name="item.refresh.key" :size="12" :color="item.refresh.color" />
                <text class="meta-text">自动刷新</text>
              </view>
            </view>
          </view>
        </view>

        <view class="summary-body">
          <text class="main-text">
            早上好！助手连夜为您分析了来自 <text class="highlight">8 个群聊</text> 的 
            <text class="highlight">247 条消息</text>。
          </text>
          
          <view v-if="!expandedSummary" class="glass-box collapsed">
            <text class="list-text">
              • <text class="highlight">3 项紧急任务</text> 需今日处理{{"\n"}}
              • <text class="highlight">2 个项目截止</text> 本周临近{{"\n"}}
              • <text class="highlight">5 个新文件</text> 在设计组群分享{{"\n"}}
              • <text class="highlight">1 个会议</text> 安排在下午 3:00
            </text>
          </view>

          <view v-else class="glass-box expanded">
            <view class="section">
              <text class="section-title">📊 概览</text>
              <text class="section-text">
                今日各个工作群组活跃度较高。产品组正在协调即将发布的版本，设计组已分享最终视觉稿供评审。
              </text>
            </view>
            
            <view class="section">
              <text class="section-title">⚡ 优先行动</text>
              <view class="list-col">
                <text class="list-item">• 完成 PR #456 代码评审 (截止: 14:00)</text>
                <text class="list-item">• 审批最终设计素材 (截止: 17:00)</text>
                <text class="list-item">• 准备客户会议演示文稿</text>
              </view>
            </view>
            
             <view class="section">
              <text class="section-title">📅 本周展望</text>
              <text class="section-text">
                产品发布定于周五。市场部需要在周三前确认文案。
              </text>
            </view>
          </view>

          <view class="toggle-btn" @click="toggleSummary">
            <text class="btn-text">{{ expandedSummary ? '收起' : '查看完整总结' }}</text>
			<MyIcon v-if="expandedSummary" :name="item.shrink.key" :size="16" :color="item.shrink.color"/>
			<MyIcon  v-else :name="item.expand.key" :size="16" :color="item.expand.color"/>
          </view>
        </view>
      </view>
    </view>

    <view class="section-wrapper">
      <view class="section-header">
		<MyIcon :name="item.alert.key" :size="20" :color="item.alert.red"/>
        <text class="section-heading">今日关键任务</text>
        <view class="badge badge-red-light ml-auto">
          <text class="badge-text text-red">3 项紧急</text>
        </view>
      </view>

      <view class="task-list">
        <view class="card task-card border-red">
          <view class="task-row">
            <view class="icon-square bg-red-100">
			  <MyIcon :name="item.alert.key" :size="20" :color="item.alert.red1"/>
            </view>
            <view class="task-content">
              <view class="tags-row">
                <view class="badge badge-red-light"><text class="badge-text text-red">紧急</text></view>
                <view class="badge badge-outline"><text class="badge-text">截止日期</text></view>
              </view>
              <text class="task-title">完成 PR #456 代码评审</text>
              <text class="task-desc">后端团队需要批准才能继续部署。已阻塞 3 名开发人员。</text>
              <view class="task-meta">
				  <MyIcon :name="item.clock.key" :size="16" :color="item.clock.gray"/>
                <text class="meta-label">截止: 今天 14:00</text>
              </view>
              <view class="platform-tag bg-green-50">
                <view class="dot bg-green"></view>
                <text class="platform-name">微信: 产品研发组</text>
              </view>
            </view>
          </view>
        </view>

        <view class="card task-card border-orange">
          <view class="task-row">
            <view class="icon-square bg-orange-100">
			  <MyIcon :name="item.file.key" :size="20" :color="item.file.orange"/>
            </view>
            <view class="task-content">
              <view class="tags-row">
                <view class="badge badge-orange-light"><text class="badge-text text-orange">重要</text></view>
                <view class="badge badge-outline"><text class="badge-text">任务</text></view>
                <view class="badge badge-outline"><text class="badge-text">含文件</text></view>
              </view>
              <text class="task-title">审批最终设计素材</text>
              <text class="task-desc">设计组已准备好新仪表盘功能的最终视觉稿。</text>
              <view class="task-meta">
                <MyIcon :name="item.clock.key" :size="16" :color="item.clock.gray"/>
                <text class="meta-label">截止: 今天 17:00</text>
              </view>
               <view class="flex-between">
                <view class="platform-tag bg-blue-50">
                  <view class="dot bg-blue"></view>
                  <text class="platform-name">钉钉: 设计组</text>
                </view>
                <view class="file-count">
                    <Paperclip size="16" color="#4b5563" />
                    <text class="file-text">3 个文件</text>
                </view>
              </view>
            </view>
          </view>
        </view>

         <view class="card task-card border-blue">
          <view class="task-row">
            <view class="icon-square bg-blue-100">
			  <MyIcon :name="item.trendingup.key" :size="20" :color="item.trendingup.blue"/>
            </view>
            <view class="task-content">
              <view class="tags-row">
                <view class="badge badge-blue-light"><text class="badge-text text-blue">高优先级</text></view>
                <view class="badge badge-outline"><text class="badge-text">日程</text></view>
              </view>
              <text class="task-title">准备客户演示文稿</text>
              <text class="task-desc">下午 3 点与大客户会议。需准备更新的数据指标和演示。</text>
              <view class="task-meta">
                <MyIcon :name="item.clock.key" :size="16" :color="item.clock.gray"/>
                <text class="meta-label">会议: 今天 15:00</text>
              </view>
              <view class="platform-tag bg-purple-50">
                <view class="dot bg-purple"></view>
                <text class="platform-name">QQ: 销售组</text>
              </view>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <view class="section-wrapper">
      <text class="section-heading mb-3">即将到来的截止日期</text>
      
      <view class="card padding-card">
        <view class="deadline-list">
          <view class="deadline-item">
            <view class="date-box bg-grad-red">
              <text class="date-sm">今天</text>
              <text class="date-lg">17</text>
            </view>
            <view class="flex-1">
              <text class="item-title">代码评审与设计</text>
              <text class="item-desc">2 项任务今日截止</text>
            </view>
            <view class="badge badge-red-light"><text class="badge-text text-red">今天</text></view>
          </view>

          <view class="deadline-item border-top">
            <view class="date-box bg-grad-orange">
              <text class="date-sm">周三</text>
              <text class="date-lg">19</text>
            </view>
            <view class="flex-1">
              <text class="item-title">市场文案审批</text>
              <text class="item-desc">发布活动相关物料</text>
            </view>
            <view class="badge badge-orange-light"><text class="badge-text text-orange">2 天后</text></view>
          </view>

          <view class="deadline-item border-top">
            <view class="date-box bg-grad-blue">
              <text class="date-sm">周五</text>
              <text class="date-lg">21</text>
            </view>
            <view class="flex-1">
              <text class="item-title">产品发布日</text>
              <text class="item-desc">v2.0 版本生产环境发布</text>
            </view>
            <view class="badge badge-blue-light"><text class="badge-text text-blue">4 天后</text></view>
          </view>
        </view>
      </view>
    </view>

    <view class="section-wrapper">
      <view class="flex-between mb-3">
        <text class="section-heading">今日收集的文件</text>
        <view class="badge"><text>5 个文件</text></view>
      </view>
      <view class="card padding-card">
        <view class="file-grid">
          <view class="file-item file-red-bg">
            <view class="icon-square-sm bg-red-100">
			 <MyIcon :name="item.file.key" :size="16" :color="item.file.red1"/>
            </view>
            <text class="file-name">Dashboard_Final.pdf</text>
            <text class="file-meta">设计组 • 2.1 MB</text>
          </view>

          <view class="file-item file-blue-bg">
            <view class="icon-square-sm bg-blue-100">
               <MyIcon :name="item.file.key" :size="16" :color="item.file.blue"/>
            </view>
            <text class="file-name">Metrics_Q4.xlsx</text>
            <text class="file-meta">销售组 • 456 KB</text>
          </view>

          <view class="file-item file-purple-bg">
            <view class="icon-square-sm bg-purple-100">
              <MyIcon :name="item.file.key" :size="16" :color="item.file.violet"/>
            </view>
            <text class="file-name">Mockup_v2.fig</text>
            <text class="file-meta">设计组 • 3.2 MB</text>
          </view>

          <view class="file-item file-green-bg">
            <view class="icon-square-sm bg-green-100">
               <MyIcon :name="item.file.key" :size="16" :color="item.file.green"/>
            </view>
            <text class="file-name">API_Docs.docx</text>
            <text class="file-meta">产品组 • 890 KB</text>
          </view>
        </view>

        <view class="view-all-btn">
          <text class="btn-text-gray">查看所有文件 →</text>
        </view>
      </view>
    </view>

    <view class="card info-banner">
        <view class="flex-row gap-3">
			  <MyIcon :name="item.insights.key" :size="20" :color="item.insights.blue"/>
             <view class="flex-1">
                 <text class="banner-title">AI 智能驱动</text>
                 <text class="banner-desc">助手正在后台监测您的群聊，并自动为您提取重要信息。</text>
             </view>
        </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';
import { 
  Sparkles, ChevronDown, ChevronUp, Clock, AlertCircle, 
  FileText, Paperclip, TrendingUp, RefreshCw 
} from 'lucide-vue-next';
import MyIcon from "../Icon/Icon.vue"

const expandedSummary = ref(false);
const toggleSummary = () => {
  expandedSummary.value = !expandedSummary.value; //取反
};

const item = reactive({
	insights:{
		key:"insights",
		white:"#ffffff",
		blue:"#2563eb"
	},
	clock:{
		key:"history",
		white:"rgba(255,255,255,0.8)",
		gray:"#6b7280",
	},
	refresh:{
		key:"refresh",
		color:"rgba(255,255,255,0.8)"
	},
	expand:{
		key:"expand",
		color:"#ffffff"
	},
	shrink:{
		key:"shrink",
		color:"#ffffff"
	},
	alert:{
		key:"alert",
		red:"#ef4444",
		red1:"#dc2626",
	},
	file:{
		key:"file",
		orange:"#ea580c",
		red1:"#dc2626",
		blue:"#2563eb",
		violet:"#9333ea",
		green:"#16a34a"
		
	},
	trendingup:{
		key:"trendingup",
		blue:"#2563eb"
	}
})
</script>

<style scoped lang="scss">
/* --- 核心修复：通用布局类 --- */
.icon-white{
	color: #ffffff
}
.container { padding: 16px; padding-bottom: 100px; }
.flex-row { display: flex; flex-direction: row; align-items: center; }
.flex-between { display: flex; flex-direction: row; align-items: center; justify-content: space-between; }
.gap-3 { gap: 12px; }
.ml-auto { margin-left: auto; }
.flex-1 { flex: 1; }
.mb-3 { margin-bottom: 12px; display: block; }

/* --- 核心修复：卡片基础样式 --- */
.card {
  background: #ffffff;
  border-radius: 16px;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05);
  overflow: hidden;
}
.padding-card { padding: 16px; }

/* Header */
.header { padding-top: 16px; margin-bottom: 16px; }
.header-content { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 24px; font-weight: bold; color: var(--gray-900); display: block; margin-bottom: 4px; }
.subtitle { font-size: 14px; color: var(--gray-600); }
.header-icon { 
  width: 48px; height: 48px; border-radius: 16px; 
  background: linear-gradient(135deg, var(--blue-500), var(--purple-600));
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
}

/* AI Card (Gradient Background) */
.ai-card {
  background: linear-gradient(135deg, var(--blue-500), var(--purple-600), var(--indigo-600));
  padding: 20px; margin-bottom: 16px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1);
}
.blob { position: absolute; border-radius: 50%; background: rgba(255,255,255,0.1); filter: blur(40px); }
.blob-1 { width: 128px; height: 128px; top: 0; right: 0; }
.blob-2 { width: 96px; height: 96px; bottom: 0; left: 0; }
.card-content { position: relative; z-index: 10; }
.card-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.icon-sm-box { 
  width: 32px; height: 32px; background: rgba(255,255,255,0.2); 
  border-radius: 8px; display: flex; align-items: center; justify-content: center; backdrop-filter: blur(4px);
}
.card-title { color: white; font-weight: 600; font-size: 16px; display: block; margin-bottom: 2px;}
.meta-row { display: flex; align-items: center; gap: 8px; }
.meta-text { font-size: 12px; color: rgba(255,255,255,0.8); margin-left: 4px; }
.meta-dot { color: rgba(255,255,255,0.8); font-size: 12px; }
.main-text { color: rgba(255,255,255,0.95); line-height: 1.6; font-size: 14px; display: block; margin-bottom: 12px;}
.highlight { font-weight: 600; color: white; }

/* Glass Box (Expanded/Collapsed) */
.glass-box { background: rgba(255,255,255,0.1); backdrop-filter: blur(4px); border-radius: 12px; padding: 12px; margin-bottom: 12px;}
.expanded { padding: 16px; }
.list-text { color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.8; }
.section { margin-bottom: 12px; }
.section-title { color: white; font-weight: 600; font-size: 14px; display: block; margin-bottom: 4px; }
.section-text { color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.5; }
.list-col { display: flex; flex-direction: column; gap: 6px; }
.list-item { color: rgba(255,255,255,0.9); font-size: 14px; }

/* Toggle Button */
.toggle-btn { 
  display: flex; justify-content: space-between; align-items: center; 
  padding: 8px; border-radius: 4px;
}
.toggle-btn:active { background: rgba(255,255,255,0.1); }
.btn-text { color: white; font-size: 14px; font-weight: 500; }

/* Tasks Section */
.section-wrapper { margin-bottom: 16px; }
.section-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.section-heading { font-weight: 600; color: var(--gray-900); font-size: 16px;}

/* Task Card */
.task-list { display: flex; flex-direction: column; gap: 12px; }
.task-card { padding: 16px; border-left: 4px solid transparent; }
.border-red { border-left-color: var(--red-500); }
.border-orange { border-left-color: var(--orange-500); }
.border-blue { border-left-color: var(--blue-500); }

.task-row { display: flex; align-items: flex-start; gap: 12px; }
.icon-square { width: 40px; height: 40px; border-radius: 12px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.bg-red-100 { background: var(--red-100); }
.bg-orange-100 { background: var(--orange-100); }
.bg-blue-100 { background: var(--blue-100); }

.task-content { flex: 1; min-width: 0; }
.tags-row { display: flex; gap: 8px; margin-bottom: 8px; }
.badge { padding: 2px 8px; border-radius: 4px; font-size: 12px; }
.badge-red-light { background: var(--red-100); }
.badge-orange-light { background: var(--orange-100); }
.badge-blue-light { background: var(--blue-100); }
.badge-outline { border: 1px solid var(--gray-200); color: var(--gray-700); }
.text-red { color: var(--red-700); font-weight: 500; }
.text-orange { color: var(--orange-700); font-weight: 500; }
.text-blue { color: var(--blue-700); font-weight: 500; }



.task-title { font-weight: 600; color: var(--gray-900); font-size: 14px; margin-bottom: 4px; display: block;}
.task-desc { color: var(--gray-600); font-size: 13px; margin-bottom: 8px; display: block; }
.task-meta { display: flex; align-items: center; gap: 4px; margin-bottom: 8px; }
.meta-label { color: var(--gray-500); font-size: 13px; }

.platform-tag { display: flex; align-items: center; gap: 6px; padding: 4px 8px; border-radius: 8px; width: fit-content; }
.bg-green-50 { background: var(--green-50); }
.bg-blue-50 { background: var(--blue-50); }
.bg-purple-50 { background: var(--purple-50); }
.dot { width: 8px; height: 8px; border-radius: 50%; }
.bg-green { background: var(--green-500); }
.bg-blue { background: var(--blue-500); }
.bg-purple { background: var(--purple-500); }
.platform-name { font-size: 12px; color: var(--gray-700); }
.file-count { display: flex; align-items: center; gap: 4px; }
.file-text { font-size: 12px; color: var(--gray-600); }

/* Upcoming Deadlines */
.deadline-list { display: flex; flex-direction: column; }
.deadline-item { display: flex; align-items: center; gap: 12px; padding-top: 12px; padding-bottom: 12px; }
.border-top { border-top: 1px solid var(--gray-100); }
.date-box { 
  width: 48px; height: 48px; border-radius: 12px; 
  display: flex; flex-direction: column; align-items: center; justify-content: center;
  color: white; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
}
.bg-grad-red { background: linear-gradient(135deg, var(--red-500), var(--orange-500)); }
.bg-grad-orange { background: linear-gradient(135deg, var(--orange-400), var(--yellow-500)); }
.bg-grad-blue { background: linear-gradient(135deg, var(--blue-500), var(--purple-500)); }
.date-sm { font-size: 12px; opacity: 0.9; }
.date-lg { font-size: 18px; font-weight: bold; line-height: 1; }
.item-title { font-size: 14px; font-weight: 500; color: var(--gray-900); display: block; }
.item-desc { font-size: 12px; color: var(--gray-500); }

/* Files Grid */
.file-grid { display: grid; grid-template-columns: 1fr 1fr; gap: 12px; margin-bottom: 12px; }
.file-item { 
  padding: 12px; border-radius: 12px; border: 1px solid transparent; 
  display: flex; flex-direction: column; 
}
.file-red-bg { background: linear-gradient(135deg, var(--red-50), var(--orange-50)); border-color: var(--red-100); }
.file-blue-bg { background: linear-gradient(135deg, var(--blue-50), var(--indigo-50)); border-color: var(--blue-100); }
.file-purple-bg { background: linear-gradient(135deg, var(--purple-50), var(--pink-50)); border-color: var(--purple-100); }
.file-green-bg { background: linear-gradient(135deg, var(--green-50), var(--green-100)); border-color: var(--green-100); }

.icon-square-sm { 
  width: 40px; height: 40px; border-radius: 8px; margin-bottom: 8px;
  display: flex; align-items: center; justify-content: center; 
}
.bg-blue-100 { background: var(--blue-100); }
.bg-purple-100 { background: var(--purple-100); }
.bg-green-100 { background: var(--green-100); }

.file-name { font-size: 14px; font-weight: 500; color: var(--gray-900); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; display: block; margin-bottom: 4px; }
.file-meta { font-size: 12px; color: var(--gray-500); }

.view-all-btn { width: 100%; display: flex; justify-content: center; padding-top: 8px; }
.btn-text-gray { font-size: 14px; color: var(--gray-600); }

/* Info Banner */
.info-banner { 
    background: linear-gradient(to right, var(--blue-50), var(--purple-50));
    border: 1px solid var(--blue-100); border-radius: 16px; padding: 16px;
}
.banner-title { font-size: 14px; color: var(--gray-900); font-weight: 600; margin-bottom: 4px; display: block;}
.banner-desc { font-size: 13px; color: var(--gray-700); }
</style>