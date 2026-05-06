<template>
  <view class="platform-badge-wrapper">
    <view class="platform-icon-box" :class="getPlatformClass(platformType)">
      <MyIcon :name="getPlatformConfig(platformType).icon" :size="12" />
    </view>
    <text class="platform-name">{{ getPlatformName(platformType) }}</text>
  </view>
</template>

<script setup lang="ts">
import MyIcon from '@/components/Icon/Icon.vue';
import { getPlatformClass, getPlatformName, getPlatformConfig } from '@/constants/platformConfig';

const props = defineProps({
  platformType: {
    type: String,
    required: true
  }
});
</script>

<style scoped lang="scss">
.platform-badge-wrapper { 
  display: inline-flex;
  align-items: center;
  gap: 6px;
}

.platform-icon-box { 
  width: 18px; 
  height: 18px; 
  border-radius: 4px; 
  display: flex; 
  align-items: center; 
  justify-content: center;
  flex-shrink: 0;
  transition: transform 0.2s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.platform-icon-box:active {
  transform: scale(0.9);
}

.platform-name { 
  font-size: 12px; 
  font-weight: 600;
  white-space: nowrap;
}

/* 飞书 - 蓝色系 */
.badge-feishu {
  background: #E6F7FF;
  color: #0050B3;
  
  :deep(.my-svg-icon) {
    background-color: #0050B3 !important;
  }
}

/* 企业微信 - 绿色系 */
.badge-wechat {
  background: #F0FDF4;
  color: #166534;
  
  :deep(.my-svg-icon) {
    background-color: #166534 !important;
  }
}

/* Discover - 黄色系 */
.badge-discover {
  background: #FFF7ED;
  color: #92400E;
  
  :deep(.my-svg-icon) {
    background-color: #92400E !important;
  }
}

/* Slack - 紫色系 */
.badge-slack {
  background: #FAF5FF;
  color: #6D28D9;
  
  :deep(.my-svg-icon) {
    background-color: #6D28D9 !important;
  }
}

/* Telegram - 天蓝色系 */
.badge-telegram {
  background: #EFF6FF;
  color: #0C4A6E;
  
  :deep(.my-svg-icon) {
    background-color: #0C4A6E !important;
  }
}

/* QQ - 蓝色系 */
.badge-qq {
  background: #EFF6FF;
  color: #1E3A8A;
  
  :deep(.my-svg-icon) {
    background-color: #1E3A8A !important;
  }
}
</style>
