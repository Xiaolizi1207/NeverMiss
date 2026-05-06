<template>
  <view class="container">
    <view class="header">
      <view class="title-row">
        <Clock size="24" color="#4f46e5" />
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

      <view v-for="summary in summaries" :key="summary.id" class="history-card">
        <view class="card-padding">
          <view class="card-top">
            <view class="top-left">
              <view class="icon-box bg-grad-indigo">
                <FileText size="24" color="#ffffff" />
              </view>
              <view>
                <text class="date-title">{{ summary.date }}</text>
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
              <CheckSquare size="14" color="#2563eb" />
              <text class="mini-num">{{ summary.tasksCount }}</text>
              <text class="mini-label">任务</text>
            </view>
            <view class="mini-stat-item bg-purple-50">
              <Paperclip size="14" color="#9333ea" />
              <text class="mini-num">{{ summary.filesCount }}</text>
              <text class="mini-label">文件</text>
            </view>
            <view class="mini-stat-item bg-green-50">
              <FileText size="14" color="#16a34a" />
              <text class="mini-num">{{ summary.messagesAnalyzed }}</text>
              <text class="mini-label">消息</text>
            </view>
          </view>

          <view class="actions-row">
            <view class="btn btn-outline flex-1">
              <Eye size="14" color="#374151" />
              <text class="btn-text">查看完整简报</text>
            </view>
            <view class="btn btn-ghost">
              <Download size="14" color="#374151" />
            </view>
          </view>
        </view>

        <view v-if="summary.status === 'current'" class="active-bar">
          <text class="active-bar-text">当前最新简报</text>
          <ChevronRight size="16" color="#9ca3af" />
        </view>
      </view>
    </view>

    <view class="btn btn-outline w-full mb-16">
      <text class="btn-text">加载更多历史记录</text>
    </view>

    <view class="weekly-card bg-grad-weekly">
      <view class="weekly-header">
        <view class="icon-circle">
          <Clock size="24" color="#4f46e5" />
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

    <view class="card export-card">
      <text class="export-title">导出选项</text>
      <view class="export-list">
        <view class="btn btn-outline justify-start">
          <FileText size="16" color="#374151" />
          <text class="btn-text ml-2">导出为 PDF</text>
        </view>
        <view class="btn btn-outline justify-start">
          <FileText size="16" color="#374151" />
          <text class="btn-text ml-2">导出为 Markdown</text>
        </view>
        <view class="btn btn-outline justify-start">
          <Download size="16" color="#374151" />
          <text class="btn-text ml-2">下载所有简报数据</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { 
  Clock, FileText, Paperclip, CheckSquare, ChevronRight, Download, Eye 
} from 'lucide-vue-next';

// 汉化模拟数据，文案更贴合实际业务场景
const summaries = [
  {
    id: '1',
    date: '今天',
    fullDate: '2025年11月17日 周一',
    preview: '今日事务繁忙：包含3项紧急任务、2个项目截止节点及5个新设计文件。重点关注：代码评审、客户演示复盘、UI设计定稿。',
    tasksCount: 8,
    filesCount: 5,
    messagesAnalyzed: 247,
    status: 'current'
  },
  {
    id: '2',
    date: '昨天',
    fullDate: '2025年11月16日 周日',
    preview: '周末协同：处理少量事务。规划下周工作重点，审查战略文档，并确认了2项后续跟进任务。',
    tasksCount: 2,
    filesCount: 3,
    messagesAnalyzed: 89,
    status: 'completed'
  },
  {
    id: '3',
    date: '11月15日',
    fullDate: '2025年11月15日 周六',
    preview: '事务较少：晚间进行了紧急 Bug 修复协调，快速部署已成功完成。',
    tasksCount: 1,
    filesCount: 1,
    messagesAnalyzed: 34,
    status: 'completed'
  },
  {
    id: '4',
    date: '11月14日',
    fullDate: '2025年11月14日 周五',
    preview: '高强度工作日：完成冲刺规划，召开4场团队会议及项目启动会。Q4 产品路线图取得重大进展。',
    tasksCount: 12,
    filesCount: 18,
    messagesAnalyzed: 456,
    status: 'completed'
  },
  {
    id: '5',
    date: '11月13日',
    fullDate: '2025年11月13日 周四',
    preview: '客户演示与反馈收集：成功关闭2个行动项。新功能获得客户积极评价，需跟进后续需求文档。',
    tasksCount: 7,
    filesCount: 9,
    messagesAnalyzed: 312,
    status: 'completed'
  },
  {
    id: '6',
    date: '11月12日',
    fullDate: '2025年11月12日 周三',
    preview: '周中检查与进度回顾：仪表盘组件设计迭代。后端 API 变更已归档。',
    tasksCount: 6,
    filesCount: 7,
    messagesAnalyzed: 278,
    status: 'completed'
  },
  {
    id: '7',
    date: '11月11日',
    fullDate: '2025年11月11日 周二',
    preview: '各团队周启动会：讨论新功能提案，启动双十一营销活动复盘规划。',
    tasksCount: 9,
    filesCount: 12,
    messagesAnalyzed: 389,
    status: 'completed'
  },
  {
    id: '8',
    date: '11月10日',
    fullDate: '2025年11月10日 周一',
    preview: '周一例会：团队对齐 Q4 目标，分配本周高优先级任务。',
    tasksCount: 8,
    filesCount: 6,
    messagesAnalyzed: 301,
    status: 'completed'
  }
];
</script>

<style scoped lang="scss">
/* 基础布局 */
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
.btn-ghost { background: transparent; }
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

/* Export Card */
.export-card { padding: 16px; background: white; border-radius: 16px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); }
.export-title { font-size: 16px; font-weight: 600; color: var(--gray-900); margin-bottom: 12px; display: block; }
.export-list { display: flex; flex-direction: column; gap: 8px; }
</style>