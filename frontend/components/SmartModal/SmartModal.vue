<template>
  <view v-if="visible" class="modal-mask" @click="handleMaskClick">
    <view class="modal-content" :class="{ 'modal-show': visible }" @click.stop>
      
      <view class="modal-header">
        <view class="header-title-row">
          <slot name="titleIcon"></slot>
          <text class="modal-title">{{ title }}</text>
        </view>
        <view class="close-btn" @click="close">
          <MyIcon name="cancel" :size="16" color="#6b7280" /> 
        </view>
      </view>

      <view class="modal-body">
        <slot></slot>
      </view>

      <view class="modal-footer" v-if="confirmText">
        <view class="btn btn-primary" @click="confirm">
          <slot name="buttonIcon"></slot>
          <text class="btn-text">{{ confirmText }}</text>
        </view>
      </view>
      
    </view>
  </view>
</template>

<script setup lang="ts">
import { defineProps, defineEmits } from 'vue';
import MyIcon from '../Icon/Icon.vue'; 

const props = defineProps({
  visible: { type: Boolean, default: false },
  title: { type: String, default: '提示' },
  confirmText: { type: String, default: '确定' }
});
const emit = defineEmits(['update:visible', 'confirm']);

const close = () => emit('update:visible', false);
const handleMaskClick = () => close(); // 点击遮罩直接关闭，充当了"取消"功能
const confirm = () => { emit('confirm'); close(); };
</script>

<style scoped>
/* 样式与之前类似，但去掉了双按钮逻辑 */
.modal-mask { position: fixed; inset: 0; background: rgba(17, 24, 39, 0.4); backdrop-filter: blur(4px); z-index: 999; display: flex; align-items: center; justify-content: center; animation: fadeIn 0.2s; }
.modal-content { width: 85%; max-width: 320px; background: #ffffff; border-radius: 20px; box-shadow: 0 25px 50px -12px rgba(0,0,0,0.25); transform: scale(0.95); opacity: 0; padding-bottom: 8px;}
.modal-show { transform: scale(1); opacity: 1; transition: all 0.3s cubic-bezier(0.34, 1.56, 0.64, 1); }
.modal-header { padding: 20px 20px 10px; display: flex; justify-content: space-between; align-items: center; }
.header-title-row { display: flex; align-items: center; gap: 8px; }
.modal-title { font-size: 17px; font-weight: 600; color: #111827; }
.close-btn { width: 28px; height: 28px; background: #f3f4f6; border-radius: 50%; display: flex; align-items: center; justify-content: center; cursor: pointer; }
.modal-body { padding: 10px 20px 20px; }
.modal-footer { padding: 0 20px 12px; }
.btn-primary { 
  display: flex; justify-content: center; align-items: center; gap: 8px;
  background: linear-gradient(135deg, #3b82f6, #9333ea); 
  padding: 12px 0; border-radius: 12px; cursor: pointer; transition: transform 0.1s;
}
.btn-primary:active { transform: scale(0.97); }
.btn-text { color: #ffffff; font-size: 15px; font-weight: 600; }
@keyframes fadeIn { from { opacity: 0; } to { opacity: 1; } }
</style>