/**
 * 平台配置系统
 * 定义各平台的样式、颜色、图标等属性
 */

export const PLATFORM_CONFIG = {
  // 飞书
  Feishu: {
    name: '飞书',
    icon: 'Plane',
    badgeClass: 'badge-feishu',
    badgeStyle: {
      background: '#1890FF',
      borderColor: '#40A9FF',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #1890FF, #096DD9)',
    tagColor: '#1890FF'
  },

  // 企业微信
  WeChat: {
    name: '企业微信',
    icon: 'MessageCircle',
    badgeClass: 'badge-wechat',
    badgeStyle: {
      background: '#22C55E',
      borderColor: '#86EFAC',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #22C55E, #16A34A)',
    tagColor: '#22C55E'
  },

  // Discover
  Discover: {
    name: 'Discover',
    icon: 'Compass',
    badgeClass: 'badge-discover',
    badgeStyle: {
      background: '#F59E0B',
      borderColor: '#FCD34D',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #F59E0B, #D97706)',
    tagColor: '#F59E0B'
  },

  // Slack
  Slack: {
    name: 'Slack',
    icon: 'Hash',
    badgeClass: 'badge-slack',
    badgeStyle: {
      background: '#611F69',
      borderColor: '#9333EA',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #611F69, #7C3AED)',
    tagColor: '#7C3AED'
  },

  // Telegram
  Telegram: {
    name: 'Telegram',
    icon: 'Send',
    badgeClass: 'badge-telegram',
    badgeStyle: {
      background: '#0088CC',
      borderColor: '#00A8E8',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #0088CC, #0096D6)',
    tagColor: '#0088CC'
  },

  // QQ（备用）
  QQ: {
    name: 'QQ',
    icon: 'MessageSquare',
    badgeClass: 'badge-qq',
    badgeStyle: {
      background: '#1E90FF',
      borderColor: '#4169E1',
      color: '#ffffff'
    },
    gradient: 'linear-gradient(135deg, #1E90FF, #6495ED)',
    tagColor: '#1E90FF'
  }
};

/**
 * 根据平台类型获取配置
 * @param {string} platformType - 平台类型
 * @returns {Object} 平台配置对象
 */
export function getPlatformConfig(platformType) {
  if (!platformType) return PLATFORM_CONFIG.Discover; // 默认值
  
  const normalized = normalizedPlatformType(platformType);
  return PLATFORM_CONFIG[normalized] || PLATFORM_CONFIG.Discover;
}

/**
 * 标准化平台类型名称
 * @param {string} platformType - 原始平台类型
 * @returns {string} 标准化后的平台类型
 */
export function normalizedPlatformType(platformType) {
  if (!platformType) return 'Discover';
  
  const type = platformType.toLowerCase();
  
  if (type.includes('feishu') || type === '飞书') return 'Feishu';
  if (type.includes('wechat') || type.includes('企业微信')) return 'WeChat';
  if (type.includes('discover')) return 'Discover';
  if (type.includes('slack')) return 'Slack';
  if (type.includes('telegram')) return 'Telegram';
  if (type.includes('qq')) return 'QQ';
  
  // 默认返回第一个匹配的类型
  return 'Discover';
}

/**
 * 获取平台的展示名称
 * @param {string} platformType - 平台类型
 * @returns {string} 中文展示名称
 */
export function getPlatformName(platformType) {
  return getPlatformConfig(platformType).name;
}

/**
 * 获取平台的样式类名
 * @param {string} platformType - 平台类型
 * @returns {string} CSS 类名
 */
export function getPlatformClass(platformType) {
  return getPlatformConfig(platformType).badgeClass;
}

/**
 * 获取平台的渐变色
 * @param {string} platformType - 平台类型
 * @returns {string} 渐变色 CSS 值
 */
export function getPlatformGradient(platformType) {
  return getPlatformConfig(platformType).gradient;
}

/**
 * 获取平台的主要颜色
 * @param {string} platformType - 平台类型
 * @returns {string} 颜色值（HEX）
 */
export function getPlatformColor(platformType) {
  return getPlatformConfig(platformType).tagColor;
}
