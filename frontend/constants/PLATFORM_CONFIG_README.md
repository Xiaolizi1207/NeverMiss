# 平台配置系统使用指南

## 📋 概述

这个平台配置系统将应用中所有支持的通讯平台的样式、颜色、名称等统一管理。

## 📁 文件结构

```
constants/
  └── platformConfig.js       # 核心配置文件

components/
  └── PlatformBadge/
      └── PlatformBadge.vue   # 平台徽章组件
```

## 🎨 支持的平台

| 平台 | 英文名 | 颜色主题 | 样式类 |
|------|--------|--------|--------|
| 飞书 | Feishu | 蓝色 (#1890FF) | badge-feishu |
| 企业微信 | WeChat | 绿色 (#22C55E) | badge-wechat |
| Discover | Discover | 黄色 (#F59E0B) | badge-discover |
| Slack | Slack | 紫色 (#611F69) | badge-slack |
| Telegram | Telegram | 天蓝色 (#0088CC) | badge-telegram |
| QQ | QQ | 蓝色 (#1E90FF) | badge-qq |

## 🔧 如何使用

### 在组件中使用 PlatformBadge 组件

```vue
<template>
  <PlatformBadge :platformType="insight.platform" />
</template>

<script setup>
import PlatformBadge from '@/components/PlatformBadge/PlatformBadge.vue';
</script>
```

### 获取平台配置信息

```javascript
import { 
  getPlatformConfig,      // 获取完整配置对象
  getPlatformName,        // 获取平台名称
  getPlatformClass,       // 获取样式类名
  getPlatformGradient,    // 获取渐变色
  getPlatformColor,       // 获取主要颜色
  normalizedPlatformType  // 标准化平台类型
} from '@/constants/platformConfig';

// 获取飞书的完整配置
const config = getPlatformConfig('Feishu');

// 获取企业微信的中文名称
const name = getPlatformName('wechat'); // 返回 "企业微信"

// 获取样式类名
const cssClass = getPlatformClass('飞书'); // 返回 "badge-feishu"

// 获取平台的渐变色
const gradient = getPlatformGradient('Slack');

// 获取平台的主要颜色
const color = getPlatformColor('telegram');

// 标准化平台类型（处理各种写法）
const normalized = normalizedPlatformType('WEIXIN'); // 返回 "WeChat"
```

## ➕ 扩展新平台

### 步骤 1：在 platformConfig.js 中添加新平台配置

```javascript
export const PLATFORM_CONFIG = {
  // ... 其他平台 ...
  
  // 新平台配置
  NewPlatform: {
    name: '新平台中文名',
    icon: 'icon-name',
    badgeClass: 'badge-newplatform',
    badgeStyle: {
      background: '#YOUR_COLOR',
      borderColor: '#BORDER_COLOR',
      color: '#TEXT_COLOR'
    },
    gradient: 'linear-gradient(135deg, #COLOR1, #COLOR2)',
    tagColor: '#TAG_COLOR'
  }
};
```

### 步骤 2：更新 normalizedPlatformType 函数

```javascript
export function normalizedPlatformType(platformType) {
  const type = platformType.toLowerCase();
  
  // ... 现有条件 ...
  
  // 新增：
  if (type.includes('newplatform')) return 'NewPlatform';
  
  return 'Discover'; // 默认值
}
```

### 步骤 3：在 PlatformBadge.vue 中添加样式

```scss
/* NewPlatform - 说明色系 */
.badge-newplatform {
  background: linear-gradient(135deg, rgba(YOUR_R, YOUR_G, YOUR_B, 0.1), ...);
  border-color: #YOUR_BORDER_COLOR;
  color: #YOUR_COLOR;
  
  &:active {
    transform: scale(0.95);
    box-shadow: 0 2px 8px rgba(YOUR_R, YOUR_G, YOUR_B, 0.3);
  }
}
```

## 🎯 平台配置对象结构

```typescript
interface PlatformConfig {
  name: string;              // 平台中文名称
  icon: string;              // 图标名称（预留字段，可用于图标库）
  badgeClass: string;        // CSS 样式类名
  badgeStyle: {
    background: string;      // 背景色
    borderColor: string;     // 边框颜色
    color: string;           // 文字颜色
  };
  gradient: string;          // 渐变色（用于卡片或装饰）
  tagColor: string;          // 标签颜色（用于数据可视化）
}
```

## 💡 最佳实践

1. **颜色选择**
   - 选择有品牌辨识度的颜色
   - 亮色和深色搭配，确保对比度
   - 保持设计的视觉一致性

2. **命名规范**
   - 平台名称用 PascalCase：`Feishu`, `WeChat`
   - CSS 类名用 kebab-case：`badge-feishu`
   - 中文名称用全路字

3. **性能考虑**
   - 样式类复用，减少重复代码
   - 使用 CSS 变量管理颜色

## 🔄 更新检查清单

添加新平台时检查：

- [ ] platformConfig.js 中添加了配置？
- [ ] normalizedPlatformType 中添加了映射？
- [ ] PlatformBadge.vue 中添加了样式？
- [ ] 测试了各种输入格式的平台类型识别？
- [ ] 验证了颜色对比度？
- [ ] 更新了本文档中的"支持的平台"表格？
