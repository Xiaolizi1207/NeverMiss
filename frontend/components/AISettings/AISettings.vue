<template>
  <view class="container">
    <view class="header">
      <view class="title-row">
       <!-- <Settings size="24" color="#374151" /> -->
		<MyIcon :name="item.settings.key" :color="item.settings.black" :size="24"/>
        <text class="page-title">设置</text>
	  </view>
	  <view>
		  <text class="page-subtitle">管理 AI 偏好与系统选项</text>
	  </view>
    </view>

    <view class="card profile-card">
      <view class="profile-header">
        <view class="avatar-box">
          <!--<User size="32" color="#ffffff" />-->
		<MyIcon :name="item.User.key" :color="item.User.white1" :size="32"></MyIcon>  
        </view>
        <view class="profile-info">
          <text class="profile-name">Alex Chen</text>
          <text class="profile-email">alex.chen@company.com</text>
        </view>
        <view class="btn-icon-glass">
          <!-- <ChevronRight size="20" color="#ffffff" /> -->
		  <MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.white" :size="20"></MyIcon>
        </view>
      </view>
      
      <view class="stats-grid">
        <view class="stat-box">
          <text class="stat-num">8</text>
          <text class="stat-label">群组</text>
        </view>
        <view class="stat-box">
          <text class="stat-num">53</text>
          <text class="stat-label">任务</text>
        </view>
        <view class="stat-box">
          <text class="stat-num">247</text>
          <text class="stat-label">消息</text>
        </view>
      </view>
    </view>

    <view class="section-title">AI 摘要频率</view>
    <view class="card bg-white">
      <view class="setting-row">
        <view class="row-left">
          <view class="icon-square bg-blue-100">
            <!-- <Sparkles size="20" color="#2563eb" /> -->
			<MyIcon :name="item.Sparkles.key" :color="item.Sparkles.blue" :size="20"></MyIcon>
          </view>
          <view>
            <text class="row-title">自动摘要</text>
            <text class="row-desc">生成每日简报</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="sub-settings">
        <view class="sub-row">
          <view class="row-left">
            <!-- <Clock size="20" color="#9ca3af" /> -->
            <MyIcon :name="item.Clock.key" :color="item.Clock.gray" :size="20"></MyIcon>
			<view>
              <text class="sub-title">每天上午 9:00</text>
              <text class="sub-desc">晨间简报</text>
            </view>
          </view>
          <view class="badge badge-green"><text class="badge-text-green">运行中</text></view>
        </view>

        <view class="sub-row">
          <view class="row-left">
            <!-- <Clock size="20" color="#9ca3af" /> -->
            <MyIcon :name="item.Clock.key" :color="item.Clock.gray" :size="20"></MyIcon>
			<view>
              <text class="sub-title">每周一</text>
              <text class="sub-desc">周度概览</text>
            </view>
          </view>
          <view class="badge badge-green"><text class="badge-text-green">运行中</text></view>
        </view>

        <view class="sub-row border-none">
          <view class="row-left">
            <!-- <Clock size="20" color="#9ca3af" /> -->
            <MyIcon :name="item.Clock.key" :color="item.Clock.gray" :size="20"></MyIcon>
			<view>
              <text class="sub-title">每月 1 日</text>
              <text class="sub-desc">月度总结</text>
            </view>
          </view>
          <view class="badge badge-gray"><text class="badge-text-gray">未启用</text></view>
        </view>
      </view>

      <view class="btn-outline full-width mt-2">
        <text class="btn-text">自定义计划表</text>
      </view>
    </view>

    <view class="section-title">AI 处理能力</view>
    <view class="card bg-white">
      <view class="setting-row">
        <view class="row-left">
          <!-- <Zap size="20" color="#ca8a04" /> -->
          <MyIcon :name="item.Zap.key" :color="item.Zap.brown" :size="20"></MyIcon>
		  <view>
            <text class="row-title">实时分析</text>
            <text class="row-desc">即时检测重要信息</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row">
        <view class="row-left">
          <!-- <Sparkles size="20" color="#9333ea" /> -->
          <MyIcon :name="item.Sparkles.key" :color="item.Sparkles.blue1" :size="20"></MyIcon>
		  <view>
            <text class="row-title">智能过滤</text>
            <text class="row-desc">自动屏蔽闲聊内容</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row">
        <view class="row-left">
          <!-- <Zap size="20" color="#ea580c" /> -->
          <MyIcon :name="item.Zap.key" :color="item.Zap.red" :size="20"></MyIcon>
		  <view>
            <text class="row-title">自动任务识别</text>
            <text class="row-desc">从对话中提取待办事项</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row border-none">
        <view class="row-left">
          <!-- <Sparkles size="20" color="#2563eb" /> -->
          <MyIcon :name="item.Sparkles.key" :color="item.Sparkles.blue" :size="20"></MyIcon>
		  <view>
            <text class="row-title">AI 推理备注</text>
            <text class="row-desc">展示判定内容重要性的依据</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>
    </view>

    <view class="section-title">通知偏好</view>
    <view class="card bg-white">
      <view class="setting-row">
        <view class="row-left">
          <!-- <Bell size="20" color="#dc2626" /> -->
          <MyIcon :name="item.Bell.key" :color="item.Bell.red" :size="20"></MyIcon>
		  <view>
            <text class="row-title">紧急提醒</text>
            <text class="row-desc">关键截止日期与任务</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row">
        <view class="row-left">
          <!-- <Bell size="20" color="#ea580c" /> -->
          <MyIcon :name="item.Bell.key" :color="item.Bell.red1" :size="20"></MyIcon>
		  <view>
            <text class="row-title">重要消息</text>
            <text class="row-desc">检测到高优先级内容</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row">
        <view class="row-left">
          <!-- <Bell size="20" color="#2563eb" /> -->
          <MyIcon :name="item.Bell.key" :color="item.Bell.blue" :size="20"></MyIcon>
		  <view>
            <text class="row-title">日报就绪提醒</text>
            <text class="row-desc">简报生成完毕时</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="setting-row">
        <view class="row-left">
          <!-- <Bell size="20" color="#16a34a" /> -->
          <MyIcon :name="item.Bell.key" :color="item.Bell.green" :size="20"></MyIcon>
		  <view>
            <text class="row-title">任务提醒</text>
            <text class="row-desc">临近截止日期预警</text>
          </view>
        </view>
        <switch checked color="#2563eb" style="transform: scale(0.8)" />
      </view>

      <view class="quiet-hours">
        <view>
          <text class="row-title-sm">免打扰时段</text>
          <text class="row-desc-xs">在此期间静音通知</text>
        </view>
        <view class="badge badge-outline"><text class="badge-text-gray">22:00 - 08:00</text></view>
      </view>
    </view>

    <view class="section-title">数据同步</view>
    <view class="card bg-grad-green-light border-green">
      <view class="sync-header">
        <view class="row-left">
          <view class="icon-square bg-green-100">
            <!-- <RefreshCw size="20" color="#16a34a" /> -->
          <MyIcon :name="item.RefreshCw.key" :color="item.RefreshCw.green" :size="20"></MyIcon>
		  </view>
          <view>
            <text class="row-title">已同步</text>
            <text class="row-desc">上次同步：2分钟前</text>
          </view>
        </view>
        <view class="badge badge-green"><text class="badge-text-green">✓</text></view>
      </view>
      
      <view class="sync-list">
        <view class="sync-item">
          <text class="sync-label">微信群组</text>
          <text class="sync-status">已同步</text>
        </view>
        <view class="sync-item">
          <text class="sync-label">钉钉群组</text>
          <text class="sync-status">已同步</text>
        </view>
        <view class="sync-item">
          <text class="sync-label">QQ 群组</text>
          <text class="sync-status">已同步</text>
        </view>
      </view>
      
      <view class="btn-outline full-width mt-2">
        <text class="btn-text">立即强制同步</text>
      </view>
    </view>

    <view class="section-title">隐私与安全</view>
    <view class="card bg-white">
      <view class="nav-row">
        <view class="row-left">
          <!-- <Shield size="20" color="#2563eb" /> -->
		  <MyIcon :name="item.Shield.key" :color="item.Shield.blue" :size="20"></MyIcon>
          <view>
            <text class="row-title">数据隐私</text>
            <text class="row-desc-xs">数据处理规则说明</text>
          </view>
        </view>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
      </view>
      
      <view class="nav-row">
        <view class="row-left">
          <!-- <Lock size="20" color="#9333ea" /> -->
          <MyIcon :name="item.Lock.key" :color="item.Lock.purple" :size="20"></MyIcon>
		  <view>
            <text class="row-title">关联账户</text>
            <text class="row-desc-xs">管理平台授权与权限</text>
          </view>
        </view>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
      </view>

      <view class="nav-row border-none">
        <view class="row-left">
          <!-- <Database size="20" color="#16a34a" /> -->
          <MyIcon :name="item.Database.key" :color="item.Database.green" :size="20"></MyIcon>
		  <view>
            <text class="row-title">数据存储</text>
            <text class="row-desc-xs">本地缓存与云端设置</text>
          </view>
        </view>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
      </view>
    </view>

    <view class="section-title">更多</view>
    <view class="card bg-white">
      <view class="nav-row-simple">
        <text class="row-title">帮助与支持</text>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
	  </view>
      <view class="nav-row-simple">
        <text class="row-title">关于 AI 助手</text>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
      </view>
      <view class="nav-row-simple">
        <text class="row-title">条款与隐私政策</text>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
	  </view>
      <view class="nav-row-simple border-none">
        <text class="row-title text-red">退出登录</text>
        <!-- <ChevronRight size="20" color="#9ca3af" /> -->
		<MyIcon :name="item.ChevronRight.key" :color="item.ChevronRight.gray" :size="20"></MyIcon>
	  </view>
    </view>

    <view class="version-box">
      <text class="version-title">AI Assistant</text>
      <text class="version-num">版本 1.0.0 • Build 2025.11</text>
    </view>

    <view class="info-card">
      <view class="info-inner">
       <!-- <Sparkles size="20" color="#2563eb" style="margin-top: 2px;" /> -->
        <MyIcon :name="item.Sparkles.key" :color="item.Sparkles.blue" :size="20"></MyIcon>
		<view class="info-content">
          <text class="info-title">AI 智能驱动</text>
          <text class="info-desc">所有设置均已由 AI 优化，旨在为您提供隐私安全且高效的最佳体验。</text>
        </view>
      </view>
    </view>

  </view>
</template>

<script setup lang="ts">
import { reactive, ref } from 'vue';	
import { 
  Settings, User, Sparkles, Bell,RefreshCw, Shield, ChevronRight,
  Zap, Clock, Database, Lock
} from 'lucide-vue-next';
import MyIcon from "../Icon/Icon.vue"

const item = reactive({
	settings:{
		key:"settings",
		black:"#374151",
	},
	User:{
		key:"User",
		white1:"#ffffff",
	},
	Sparkles:{
		key:"Sparkles",
		blue:"#2563eb",
		blue1:"#9333ea",
	},
	Bell:{
		key:"Bell",
		red:"#dc2626",
		red1:"#ea580c",
		blue:"#2563eb",
		green:"#16a34a",
	},
	RefreshCw:{
		key:"RefreshCw",
		green:"#16a34a",
	},
	Shield:{
		key:"Shield",
		blue:"#2563eb",
	},
	ChevronRight:{
		key:"ChevronRight",
		white:"#ffffff",
		gray:"#9ca3af",
	},
	Zap:{
		key:"Zap",
		brown:"#ca8a04",
		red:"#ea580c",
	},
	Clock:{
		key:"Clock",
		gray:"#9ca3af",
	},
	Database:{
		key:"Database",
		green:"#16a34a",
	},
	Lock:{
		key:"Lock",
		purple:"#9333ea",
	}
})
</script>




<style scoped lang="scss">
/* 通用布局 */
.container { padding: 16px; padding-bottom: 100px; }
.section-title { font-size: 16px; font-weight: 600; color: var(--gray-900); margin: 24px 0 12px 0; display: block;}
.mt-2 { margin-top: 8px; }

/* Header */
.header { padding-top: 16px; margin-bottom: 16px; }
.title-row { display: flex; align-items: center; gap: 8px; margin-bottom: 4px; }
.page-title { font-size: 20px; font-weight: 600; color: var(--gray-900); }
.page-subtitle { font-size: 14px; color: var(--gray-600); margin-left: 32px; }

/* Profile Card */
.profile-card {
  padding: 20px; border-radius: 24px;
  background: linear-gradient(135deg, var(--blue-500), var(--purple-600), var(--indigo-600));
  box-shadow: 0 10px 15px -3px rgba(0,0,0,0.1); color: white;
}
.profile-header { display: flex; align-items: center; gap: 16px; margin-bottom: 16px; }
.avatar-box { 
  width: 64px; height: 64px; background: rgba(255,255,255,0.2); 
  border-radius: 16px; display: flex; align-items: center; justify-content: center; backdrop-filter: blur(4px);
}
.profile-info { flex: 1; }
.profile-name { font-size: 18px; font-weight: 600; display: block; margin-bottom: 4px; }
.profile-email { font-size: 14px; opacity: 0.8; }
.btn-icon-glass { 
  width: 40px; height: 40px; background: rgba(255,255,255,0.2);
  border-radius: 12px; display: flex; align-items: center; justify-content: center;
}

.stats-grid { display: grid; grid-template-columns: repeat(3, 1fr); gap: 8px; }
.stat-box { 
  background: rgba(255,255,255,0.1); padding: 8px; border-radius: 12px; 
  text-align: center; backdrop-filter: blur(4px);
}
.stat-num { font-size: 20px; font-weight: 600; display: block; margin-bottom: 2px; }
.stat-label { font-size: 12px; opacity: 0.8; }

/* Settings Card Generic */
.card { border-radius: 16px; overflow: hidden; box-shadow: 0 2px 4px rgba(0,0,0,0.05); }
.bg-white { background: white; padding: 16px; }

/* Setting Row (Icon + Text + Switch) */
.setting-row { 
  display: flex; justify-content: space-between; align-items: center; 
  padding-bottom: 16px; margin-bottom: 16px; border-bottom: 1px solid var(--gray-100);
}
.border-none { border-bottom: none; margin-bottom: 0; padding-bottom: 0; }

.row-left { display: flex; align-items: center; gap: 12px; }
.icon-square { 
  width: 40px; height: 40px; border-radius: 12px; 
  display: flex; align-items: center; justify-content: center; 
}
.bg-blue-100 { background: var(--blue-100); }
.bg-green-100 { background: var(--green-100); }

.row-title { font-size: 14px; font-weight: 600; color: var(--gray-900); display: block; }
.row-desc { font-size: 13px; color: var(--gray-600); }
.row-title-sm { font-size: 14px; color: var(--gray-900); font-weight: 500; }
.row-desc-xs { font-size: 12px; color: var(--gray-600); }

/* Sub Settings (Indented) */
.sub-settings { padding-left: 52px; padding-top: 12px; margin-top: -12px; border-top: 1px solid var(--gray-100); margin-bottom: 16px;}
.sub-row { 
  display: flex; 
  justify-content: space-between; 
  align-items: center; 
  padding: 12px 0; 
  border-bottom: 1px solid var(--gray-100);
}
.sub-title { 
	font-size: 14px; 
	color: var(--gray-900); 
	display: block;}
.sub-desc { 
	font-size: 12px; 
	color: var(--gray-500); }

/* Quiet Hours */
.quiet-hours { 
  display: flex; justify-content: space-between; align-items: center; 
  padding-top: 12px; border-top: 1px solid var(--gray-100); 
}

/* Badges */
.badge { padding: 2px 8px; border-radius: 9999px; }
.badge-green { background: var(--green-50); border: 1px solid var(--green-100); }
.badge-text-green { font-size: 12px; color: var(--green-700); font-weight: 500; }
.badge-gray { background: var(--gray-100); }
.badge-text-gray { font-size: 12px; color: var(--gray-600); font-weight: 500; }
.badge-outline { border: 1px solid var(--gray-200); }

/* Buttons */
.btn-outline { 
  border: 1px solid var(--gray-200); border-radius: 8px; padding: 10px; 
  display: flex; justify-content: center; align-items: center;
}
.full-width { width: 100%; }
.btn-text { font-size: 14px; color: var(--gray-700); font-weight: 500; }

/* Sync Card Special */
.bg-grad-green-light { 
  background: linear-gradient(to bottom right, var(--green-50), var(--emerald-50)); 
  border: 1px solid var(--green-100); padding: 16px;
}
.sync-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 12px; }
.sync-list { padding-top: 12px; border-top: 1px solid rgba(0,0,0,0.05); display: flex; flex-direction: column; gap: 8px; }
.sync-item { display: flex; justify-content: space-between; font-size: 13px; }
.sync-label { color: var(--gray-700); }
.sync-status { color: var(--green-600); font-weight: 500; }

/* Nav Rows (Arrow Right) */
.nav-row { 
  display: flex; justify-content: space-between; align-items: center; 
  padding: 12px; border-radius: 12px; margin-bottom: 4px;
}
.nav-row:active { background: var(--gray-50); }
.nav-row-simple { 
  display: flex; justify-content: space-between; align-items: center; 
  padding: 12px; border-bottom: 1px solid var(--gray-100);
}
.nav-row-simple:active { background: var(--gray-50); }
.text-red { color: var(--red-600); }

/* Version */
.version-box { text-align: center; padding: 16px;  border-radius: 16px; margin-bottom: 16px; }
.version-title { font-size: 14px; color: var(--gray-600); display: block; margin-bottom: 4px; }
.version-num { font-size: 12px; color: var(--gray-500); }

/* Info Card */
.info-card {
  padding: 16px;
  background: linear-gradient(to right, var(--blue-50), var(--purple-50));
  border: 1px solid var(--blue-100);
  border-radius: 16px;
}
.info-inner { display: flex; gap: 12px; align-items: flex-start; }
.info-content { flex: 1; }
.info-title { font-size: 14px; font-weight: 600; color: var(--gray-900); margin-bottom: 4px; display: block; }
.info-desc { font-size: 13px; color: var(--gray-700); line-height: 1.4; }
</style>