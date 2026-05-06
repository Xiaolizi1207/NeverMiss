<template>
    <view class="custom-navbar">
      <view :style="{ height: statusBarHeight + 'px' }"></view>
    </view>
    <view class="page-container" :style="{marginTop: statusBarHeight - 15  + 'px' }">
		<view class="content-wrapper">
		  <DailyBriefing v-if="activeTab === 'home'" />
		  <AIInsightsCenter v-if="activeTab === 'insights'"/>
		  <SummaryHistory v-if="activeTab === 'history'" />
		  <GroupSources v-if="activeTab === 'groups'" />
		  <NotificationsCenter v-else-if="activeTab === 'notifications'" />
		  <AISettings v-else-if="activeTab === 'settings'" />
		</view>

<!-- 底部栏 -->
    <view class="tabbar">
      <view class="tabbar-inner">
        <view 
          v-for="item in tabs" 
          :key="item.key"
          class="tab-item" 
          :class="{ active: activeTab === item.key }"
          @click="activeTab = item.key"
        >
          <Icon
            v-if="item.key === item.key"
			:name = "item.key"
            :size="20" 
            :color="getIconColor(item.key, item.activeColor)" 
			/>
          <text class="tab-text" :style="{ color: getIconColor(item.key, item.activeColor) }">
            {{ item.label }}
          </text>
          
          <view v-if="item.key === 'notifications'" class="dot-red"></view>
        </view>
      </view>
    </view>
  </view>
</template>

<script setup lang="ts">
import { ref, onMounted } from 'vue';
//初始化状态栏
let statusBarHeight =  ref(20);
// 1. 组件还是要引入的，因为 template 里要用
import { Home, Sparkles, Clock, Users, Bell, Settings } from 'lucide-vue-next';

// ... 其他组件引入 ...

const activeTab = ref('home');

// 2. tabs 数组里把 icon 属性删掉，它在小程序里没用了，只用 key 来判断
const tabs = [
  { key: 'home', label: '首页', activeColor: '#2563eb' },
  { key: 'insights', label: 'AI洞察', activeColor: '#9333ea' },
  { key: 'history', label: '历史', activeColor: '#4f46e5' },
  { key: 'groups', label: '群聊', activeColor: '#16a34a' },
  { key: 'notifications', label: '通知', activeColor: '#dc2626' },
  { key: 'settings', label: '设置', activeColor: '#374151' },
];
// 3. 提取一个辅助函数来处理颜色逻辑，保持模板整洁
const getIconColor = (key: string, activeColor: string) => {
  return activeTab.value === key ? activeColor : '#6b7280';
};

onMounted(()=>{
   // 页面加载时获取当前手机的系统信息
	const systemInfo = uni.getSystemInfoSync();
	console.log(systemInfo)
	// 获取状态栏高度 (刘海屏高度)
	 statusBarHeight.value = systemInfo.statusBarHeight;
})
</script>

<style scoped lang="scss">
	
.custom-navbar {
	position: fixed;
	  top: 0;
	  left: 0;
	  width: 100%;
	  z-index: 999;
	  background: linear-gradient(to bottom right, var(--blue-50), var(--indigo-50), var(--purple-50));
}
.page-container {
  min-height: 100vh;
  /* 背景渐变：从 blue-50 到 purple-50 */
  background: linear-gradient(to bottom right, var(--blue-50), var(--indigo-50), var(--purple-50));
}

.content-wrapper {
  max-width: 480px; /* max-w-md */
  margin: 0 auto;
}

.placeholder-box {
  padding: 40px;
  height: 80vh;
  display: flex;
  flex-direction: column;
  align-items: center;
  justify-content: center;
}
.placeholder-text {
  color: var(--gray-500);
  font-weight: bold;
  font-size: 18px;
  margin-top: 16px;
}

/* Tabbar 样式 */
.tabbar {
  position: fixed;
  bottom: 0; left: 0; right: 0;
  background: rgba(255, 255, 255, 0.8);
  backdrop-filter: blur(12px); /* backdrop-blur-lg */
  border-top: 1px solid var(--gray-200);
  box-shadow: 0 -4px 6px -1px rgba(0,0,0,0.05);
  z-index: 50;
  padding-bottom: constant(safe-area-inset-bottom); /* 适配 iPhone 底部条 */
  padding-bottom: env(safe-area-inset-bottom);
}

.tabbar-inner {
  max-width: 480px;
  margin: 0 auto;
  display: flex;
  justify-content: space-around;
  align-items: center;
  padding: 12px 8px;
}

.tab-item {
  display: flex;
  flex-direction: column;
  align-items: center;
  gap: 4px;
  padding: 4px 12px;
  border-radius: 12px;
  transition: all 0.2s;
  position: relative;
}

.tab-item.active {
  background: rgba(0,0,0,0.03); 
}

.tab-text {
  font-size: 12px;
}

.dot-red {
  position: absolute;
  top: 4px; right: 8px;
  width: 8px; height: 8px;
  background: var(--red-500);
  border-radius: 50%;
}
</style>