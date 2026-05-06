<template>
  <view class="container">
    <view class="header">
      <view class="header-content">
        <view>
          <text class="title">每日简报</text>
          <text class="subtitle">{{ formattedDate }}</text>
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
            <MyIcon v-else :name="item.expand.key" :size="16" :color="item.expand.color"/>
          </view>
        </view>
      </view>
    </view>

    <view class="section-wrapper">
      <view class="section-header">
        <MyIcon :name="item.alert.key" :size="20" :color="item.alert.red"/>
        <text class="section-heading">今日关键任务</text>
        <view class="badge badge-red-light ml-auto">
          <text class="badge-text text-red">{{ activeTasks.length }} 项待办</text>
        </view>
      </view>

      <view class="task-list-v2">
        <text v-if="activeTasks.length === 0" class="empty-text">🎉 今日任务已全部清空，太棒了！</text>
        
        <view class="swipe-wrapper" v-for="(task, index) in activeTasks" :key="String(task.id)">
          <view class="swipe-action bg-green-500" @click="completeTask(index)">
            <text class="action-text">标记已处理</text>
          </view>

          <view 
            class="v2-task-item" 
            :class="task.borderClass"
            :style="{ transform: `translateX(${task.translateX}px)`, transition: task.isMoving ? 'none' : 'transform 0.3s ease' }"
            @touchstart="onTouchStart($event, index)"
            @touchmove="onTouchMove($event, index)"
            @touchend="onTouchEnd(index)"
          >
            <view class="v2-content">
              <view class="v2-title-row">
                <text class="v2-title">{{ task.title }}</text>
                <view :class="['v2-platform-icon', task.platformBg]">
                  <text :class="['tiny-icon', task.platformText]">{{ task.platform }}</text>
                </view>
              </view>
              
              <view class="v2-meta-row">
                <view :class="['v2-time-badge', task.timeBg, task.timeColor]">
                  <MyIcon :name="item.clock.key" :size="12" :color="task.iconColor"/>
                  <text class="ml-1">{{ task.timeText }}</text>
                </view>
                <text class="v2-group-name">{{ task.group }}</text>
                <view v-if="task.hasFile" class="v2-attachment ml-2">
                  <MyIcon :name="item.paperclip.key" :size="12" :color="item.paperclip.gray"/>
                  <text class="ml-1 text-gray">{{ task.fileCount }}</text>
                </view>
              </view>
            </view>
            
            <view class="v2-avatar-group">
               <view v-for="(av, idx) in task.avatars" :key="idx" :class="['v2-avatar', av.bg, idx > 0 ? 'avatar-overlap' : '']">
                 <text>{{ av.name }}</text>
               </view>
            </view>
          </view>
        </view>
      </view>
    </view>
    
    <view class="section-wrapper">
      <view class="cal-header">
        <view class="cal-title-wrap">
          <MyIcon name="Calendar" color="#3b82f6" :size="20" />
          <text class="section-heading ml-2">工作日程表</text>
        </view>
        <view class="cal-nav">
          <view class="nav-btn" @click="prevMonth">
            <MyIcon name="ChevronRight" color="#6b7280" :size="18" style="transform: rotate(180deg);" />
          </view>
          <text class="month-label">{{ currentYear }}年 {{ currentMonth }}月</text>
          <view class="nav-btn" @click="nextMonth">
            <MyIcon name="ChevronRight" color="#6b7280" :size="18" />
          </view>
        </view>
      </view>
      
      <view class="sleek-calendar-card">
        <!-- 日期表头 -->
        <view class="calendar-header">
          <view v-for="day in ['日', '一', '二', '三', '四', '五', '六']" :key="day" class="calendar-day-header">
            <text>{{ day }}</text>
          </view>
        </view>
        
        <!-- 日历网格 -->
        <view class="calendar-grid">
          <view 
            v-for="date in calendarDates" 
            :key="date.id"
            :class="['cal-cell', { 'is-today': date.isToday, 'is-selected': selectedDate === date.day && date.isCurrentMonth }]"
            @click="date.isCurrentMonth && date.hasDeadline && showDeadlinePopup(date.day)"
            :style="!date.isCurrentMonth ? 'opacity: 0.3;' : ''"
          >
            <text class="cell-num">{{ date.day }}</text>
            <view v-if="date.hasDeadline && date.isCurrentMonth" class="task-dots">
              <view class="dot-indicator" :class="getHighestPriority(date.day)"></view>
            </view>
          </view>
        </view>
      </view>
    </view>

    <!-- 截止日期时间线抽屉 -->
    <TimelineSheet
      :visible="isDeadlineModalVisible"
      v-model:visible="isDeadlineModalVisible"
      v-model:fullScreen="isTimelineFullScreen"
      :selectedDateDisplay="selectedDateDisplay"
      :selectedDateTasks="selectedDateTasks"
      @confirm="syncToSystemCalendar"
    />

    <view class="section-wrapper">
      <view class="flex-between mb-3">
        <text class="section-heading">今日收集的文件</text>
        <view class="badge"><text>{{ collectedFiles.length }} 个文件</text></view>
      </view>
      
      <scroll-view scroll-x class="file-scroll-gallery" :show-scrollbar="false">
        <view
          v-for="file in collectedFiles"
          :key="String(file.id)"
          class="file-item"
          :class="file.cardClass"
          @click="openKbModal(file.name)"
        >
          <view class="cloud-save-btn" @click.stop="saveToCloud(file.name)">
            <MyIcon :name="item.cloudDownload.key" :size="14" :color="item.cloudDownload.gray"/>
          </view>

          <view class="file-source-tag">
            <view class="dot" :class="file.dotClass"></view>
            <text class="source-name">{{ file.groupName }}</text>
          </view>
          <view class="icon-square-sm mt-2" :class="file.iconBgClass">
             <MyIcon :name="item.file.key" :size="16" :color="file.iconColor"/>
          </view>
          <text class="file-name mt-1">{{ file.name }}</text>
          <text class="file-meta">{{ file.size }} · {{ file.timeText }}</text>
        </view>

      </scroll-view>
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
  <SmartToast ref="myToast" />
  <SmartModal 
    v-model:visible="isKbModalVisible" 
    title="添加至知识库"
    confirmText="立即添加"
    @confirm="handleAddToKb"
  >
    <template #buttonIcon>
       <MyIcon :name="item.zap.key" :size="16" color="#ffffff" />
    </template>
    <view style="display: flex; flex-direction: column; align-items: center; padding: 10px 0;">
      <view style="width: 56px; height: 56px; border-radius: 16px; background: #f3e8ff; display: flex; align-items: center; justify-content: center; margin-bottom: 12px;">
        <MyIcon :name="item.file.key" :size="28" :color="item.file.violet"/>
      </view>
      <text style="font-weight: 600; color: #111827; margin-bottom: 8px; text-align: center;">{{ currentFile }}</text>
      <text style="font-size: 13px; color: #6b7280; text-align: center; line-height: 1.5;">
        将其纳入专属 AI 知识库后，您可以随时向“智群 AI”直接提问，快速获取文档核心要点。
      </text>
    </view>
	</SmartModal>
</template>

<script setup lang="ts">
import { reactive, ref, computed, onMounted } from 'vue';
import { onBackPress } from '@dcloudio/uni-app';
import MyIcon from "../Icon/Icon.vue"
import SmartToast from '../SmartToast/SmartToast.vue';
import TimelineSheet from '../TimelineSheet/TimelineSheet.vue';
import { getWorkSchedule, getCollectedFiles } from '@/api/insight';

// 引用 Toast 组件
const myToast = ref<InstanceType<typeof SmartToast> | null>(null);
// 知识库弹窗状态
const isKbModalVisible = ref(false);
const currentFile = ref('');
const collectedFiles = ref<any[]>([]);

// 工作日程数据
const USER_ID = '2038885762736328706';// 测试 ID，后期从用户context获取
const allScheduleItems = ref([]); // 缓存当前月份的所有任务
const isLoadingSchedule = ref(false);
const scheduleError = ref('');

const completeTask = (index: number) => {
  activeTasks.value.splice(index, 1);
  // 高级用法，带颜色的优雅弹窗
  myToast.value?.show({ title: '任务已标记处理', type: 'success' });
};

// 将catalendarNav中日期的pingUser移除——仅保留addToCalendar转为syncToSystemCalendar

// 日历相关状态
const currentMonth = ref(new Date().getMonth() + 1);
const currentYear = ref(new Date().getFullYear());
const isDeadlineModalVisible = ref(false);
const isTimelineFullScreen = ref(false);
const selectedDate = ref<number | null>(null);
const selectedDateTasks = ref<any[]>([]);

// 模拟的截止日期数据（后端返回）- 混合优先级任务
const deadlineData = ref([]);

// 计算日历dates数组
const calendarDates = computed(() => {
  const year = currentYear.value;
  const month = currentMonth.value;
  const firstDay = new Date(year, month - 1, 1);
  const lastDay = new Date(year, month, 0);
  const prevLastDay = new Date(year, month - 1, 0);
  
  const firstDayOfWeek = firstDay.getDay();
  const daysInMonth = lastDay.getDate();
  const daysInPrevMonth = prevLastDay.getDate();
  
  const dates = [];
  let dateId = 0;
  const today = new Date();
  const isCurrentMonth = today.getMonth() + 1 === month && today.getFullYear() === year;
  const todayDate = today.getDate();
  
  // 前置：上月末日期
  for (let i = firstDayOfWeek - 1; i >= 0; i--) {
    dates.push({
      id: dateId++,
      day: daysInPrevMonth - i,
      isCurrentMonth: false,
      hasDeadline: false,
      isToday: false
    });
  }
  
  // 当月日期 - 从 allScheduleItems 判断是否有任务
  for (let day = 1; day <= daysInMonth; day++) {
    const hasDeadline = allScheduleItems.value.some(item => {
      const itemDate = new Date(item.dueTime);
      return itemDate.getDate() === day && itemDate.getMonth() + 1 === month && itemDate.getFullYear() === year;
    });
    
    const isSelected = selectedDate.value === day && month === currentMonth.value;
    dates.push({
      id: dateId++,
      day,
      isCurrentMonth: true,
      hasDeadline,
      isToday: isCurrentMonth && day === todayDate,
      isSelected
    });
  }
  
  // 后置：下月初日期
  const remainingCells = 42 - dates.length;
  for (let day = 1; day <= remainingCells; day++) {
    dates.push({
      id: dateId++,
      day,
      isCurrentMonth: false,
      hasDeadline: false,
      isToday: false
    });
  }
  
  return dates;
});

const selectedDateDisplay = computed(() => {
  if (!selectedDate.value) return '';
  const date = new Date(currentYear.value, currentMonth.value - 1, selectedDate.value);
  const options = { month: 'long', day: 'numeric', weekday: 'short' };
  return date.toLocaleDateString('zh-CN', options);
});

// 动态日期格式化
const formattedDate = computed(() => {
  const today = new Date();
  const year = today.getFullYear();
  const month = today.getMonth() + 1;
  const day = today.getDate();
  const weekDays = ['星期日', '星期一', '星期二', '星期三', '星期四', '星期五', '星期六'];
  const weekDay = weekDays[today.getDay()];
  return `${year}年${month}月${day}日 ${weekDay}`;
});

// 检查是否是当月
const isCurrentMonth = computed(() => {
  const today = new Date();
  return today.getMonth() + 1 === currentMonth.value && today.getFullYear() === currentYear.value;
});

// 判断该日期的最高优先级任务，返回对应 css class
const getHighestPriority = (day: number) => {
  const tasksForDay = allScheduleItems.value.filter(item => {
    const itemDate = new Date(item.dueTime);
    return itemDate.getDate() === day && 
           itemDate.getMonth() + 1 === currentMonth.value && 
           itemDate.getFullYear() === currentYear.value;
  });
  
  if (tasksForDay.length === 0) return '';
  if (tasksForDay.every(task => task.done || task.expired)) return 'muted';
  
  const priorities = tasksForDay.map(t => t.priority);
  if (priorities.some(p => p === 'P0' || p === 'P1')) return 'high';
  if (priorities.some(p => p === 'P2')) return 'medium';
  return 'low';
};

const prevMonth = () => {
  if (currentMonth.value === 1) {
    currentMonth.value = 12;
    currentYear.value -= 1;
  } else {
    currentMonth.value -= 1;
  }
  // 切换月份时加载新的数据
  loadScheduleData();
};

const nextMonth = () => {
  if (currentMonth.value === 12) {
    currentMonth.value = 1;
    currentYear.value += 1;
  } else {
    currentMonth.value += 1;
  }
  // 切换月份时加载新的数据
  loadScheduleData();
};



const showDeadlinePopup = (day: number) => {
  selectedDate.value = day;
  // 筛选该日期的任务
  const tasksForDay = allScheduleItems.value.filter(item => {
    const itemDate = new Date(item.dueTime);
    return itemDate.getDate() === day && 
           itemDate.getMonth() + 1 === currentMonth.value && 
           itemDate.getFullYear() === currentYear.value;
  });
  // 转换为时间线显示格式
  selectedDateTasks.value = tasksForDay.map(task => ({
    id: task.id,
    title: task.title,
    desc: task.content,
    count: 1,
    priority: getPriorityLevel(task.priority),
    time: formatTime(task.dueTime || task.taskCreationTime || task.createdAt),
    duration: getTimeHint(task, day),
    group: task.groupName,
    hasFile: task.fileCount > 0,
    fileCount: task.fileCount,
    type: task.itemType,
    status: task.statusDesc,
    owners: task.owners,
    platformType: task.platformType,
    primaryTimeText: getPrimaryTimeText(task, day),
    secondaryTimeText: getSecondaryTimeText(task),
    timeHint: getTimeHint(task, day),
    statusTone: task.done ? 'done' : task.expired ? 'expired' : 'active'
  }));
  isTimelineFullScreen.value = false;
  isDeadlineModalVisible.value = true;
};

// 优先级转换：P0/P1 -> high，P2 -> medium，其他 -> low
const getPriorityLevel = (priority: string): string => {
  if (priority === 'P0' || priority === 'P1') return 'high';
  if (priority === 'P2') return 'medium';
  return 'low';
};

// 时间格式化
const formatTime = (dateStr: string): string => {
  const date = new Date(dateStr);
  return `${String(date.getHours()).padStart(2, '0')}:${String(date.getMinutes()).padStart(2, '0')}`;
};

const formatMonthDayTime = (dateStr: string): string => {
  const date = new Date(dateStr);
  return `${String(date.getMonth() + 1).padStart(2, '0')}-${String(date.getDate()).padStart(2, '0')} ${formatTime(dateStr)}`;
};

const getSelectedDateValue = (day: number): Date => {
  return new Date(currentYear.value, currentMonth.value - 1, day);
};

const isSameDay = (dateA: Date, dateB: Date): boolean => {
  return dateA.getFullYear() === dateB.getFullYear()
    && dateA.getMonth() === dateB.getMonth()
    && dateA.getDate() === dateB.getDate();
};

const getPrimaryTimeText = (task: any, day: number): string => {
  const selectedDay = getSelectedDateValue(day);
  const dueTime = task.dueTime;
  const creationTime = task.taskCreationTime || task.createdAt;

  if (task.itemType === 'SCHEDULE' && dueTime) {
    return isSameDay(new Date(dueTime), selectedDay)
      ? `Meeting ${formatTime(dueTime)}`
      : `Meeting ${formatMonthDayTime(dueTime)}`;
  }

  if (dueTime) {
    return isSameDay(new Date(dueTime), selectedDay)
      ? `Due ${formatTime(dueTime)}`
      : `Due ${formatMonthDayTime(dueTime)}`;
  }

  if (creationTime) {
    return `Created ${formatTime(creationTime)}`;
  }

  return 'Time TBD';
};

const getSecondaryTimeText = (task: any): string => {
  const creationTime = task.taskCreationTime || task.createdAt;
  const updateTime = task.updatedAt;

  if (task.done && updateTime) {
    return `Done at ${formatMonthDayTime(updateTime)}`;
  }

  if (creationTime) {
    return `Created at ${formatMonthDayTime(creationTime)}`;
  }

  return '';
};

const getTimeHint = (task: any, day: number): string => {
  if (task.done) return 'Done';
  if (!task.dueTime) return task.urgent ? 'Urgent' : 'Pending';

  const selectedDay = getSelectedDateValue(day);
  const dueDate = new Date(task.dueTime);
  const selectedDateOnly = new Date(selectedDay.getFullYear(), selectedDay.getMonth(), selectedDay.getDate());
  const dueDateOnly = new Date(dueDate.getFullYear(), dueDate.getMonth(), dueDate.getDate());
  const dayDiff = Math.round((dueDateOnly.getTime() - selectedDateOnly.getTime()) / (24 * 60 * 60 * 1000));

  if (dayDiff === 0) return task.itemType === 'SCHEDULE' ? 'Selected day' : 'Due on selected day';
  if (dayDiff === 1) return task.itemType === 'SCHEDULE' ? 'Next day' : 'Due next day';
  if (dayDiff > 1) return task.itemType === 'SCHEDULE' ? `${dayDiff}d later` : `Due in ${dayDiff}d`;
  if (dayDiff === -1) return task.itemType === 'SCHEDULE' ? 'Previous day' : 'Due previous day';
  return task.itemType === 'SCHEDULE' ? `${Math.abs(dayDiff)}d ago` : `Due ${Math.abs(dayDiff)}d ago`;
};

// 加载指定月份的工作日程数据
const loadScheduleData = async () => {
  try {
    isLoadingSchedule.value = true;
    scheduleError.value = '';
    const dateStr = `${currentYear.value}-${String(currentMonth.value).padStart(2, '0')}`;
    console.log('请求日程数据参数:', { date: dateStr, userId: USER_ID });
    const response = await getWorkSchedule({ date: dateStr,userId: USER_ID});
    console.log('获取日程数据响应:', response)
    if (response != null) {
      allScheduleItems.value = response;
    } else {
      throw new Error(response.msg || '获取日程失败');
    }
  } catch (error) {
    scheduleError.value = error instanceof Error ? error.message : '加载日程失败';
    console.error('加载日程失败:', error);
    myToast.value?.show({ 
      title: scheduleError.value, 
      type: 'error' 
    });
  } finally {
    isLoadingSchedule.value = false;
  }
};

const syncToSystemCalendar = () => {
  if (selectedDateTasks.value.length === 0) return;
  myToast.value?.show({ title: '已同步至系统日历', type: 'success' });
  isTimelineFullScreen.value = false;
  isDeadlineModalVisible.value = false;
};

const getFileVisualStyle = (index: number) => {
  const stylePool = [
    { cardClass: 'file-red-bg', dotClass: 'bg-red', iconBgClass: 'bg-red-100', iconColor: item.file.red1 },
    { cardClass: 'file-blue-bg', dotClass: 'bg-blue', iconBgClass: 'bg-blue-100', iconColor: item.file.blue },
    { cardClass: 'file-purple-bg', dotClass: 'bg-purple', iconBgClass: 'bg-purple-100', iconColor: item.file.violet },
    { cardClass: 'file-green-bg', dotClass: 'bg-green', iconBgClass: 'bg-green-100', iconColor: item.file.green }
  ];
  return stylePool[index % stylePool.length];
};

const getRelativeUploadTime = (uploadTime: string) => {
  if (!uploadTime) return '';

  const normalized = uploadTime.replace(' ', 'T');
  const target = new Date(normalized);
  const now = new Date();
  const diffMs = now.getTime() - target.getTime();

  if (Number.isNaN(target.getTime()) || diffMs < 0) return uploadTime;

  const diffMinutes = Math.floor(diffMs / (1000 * 60));
  const diffHours = Math.floor(diffMs / (1000 * 60 * 60));
  const diffDays = Math.floor(diffMs / (1000 * 60 * 60 * 24));

  if (diffMinutes < 1) return '刚刚';
  if (diffMinutes < 60) return `${diffMinutes}分钟前`;
  if (diffHours < 24) return `${diffHours}小时前`;
  if (diffDays === 1) return '昨天';
  if (diffDays < 7) return `${diffDays}天前`;
  return `${target.getMonth() + 1}-${target.getDate()}`;
};

const loadCollectedFiles = async () => {
  try {
    const response = await getCollectedFiles({
      userId: USER_ID,
      current: 1,
      size: 10
    });

    const rows = Array.isArray(response) ? response : (response?.data || []);
    collectedFiles.value = rows.map((file: any, index: number) => ({
      id: file.id,
      name: file.name || '',
      size: file.size || '',
      groupName: file.groupName || '未命名群组',
      uploadTime: file.uploadTime || '',
      timeText: getRelativeUploadTime(file.uploadTime),
      ...getFileVisualStyle(index)
    }));
  } catch (error) {
    console.error('加载文件列表失败:', error);
    collectedFiles.value = [];
    myToast.value?.show({
      title: '文件加载失败',
      type: 'error'
    });
  }
};

const saveToCloud = (fileName: string) => {
  myToast.value?.show({ title: '开始下载到本地', type: 'info' });
};

// 核心革新：原预览方法改为唤起添加知识库弹窗
const openKbModal = (fileName: string) => {
  currentFile.value = fileName;
  isKbModalVisible.value = true;
};

const handleAddToKb = () => {
  // 模拟调用后端接口
  myToast.value?.show({ title: '添加成功！AI正在阅读中...', type: 'success' });
};

// 组件初始化时加载当前月份的数据
onMounted(() => {
  loadScheduleData();
  loadCollectedFiles();
});

onBackPress(() => {
  if (!isDeadlineModalVisible.value) return false;

  if (isTimelineFullScreen.value) {
    isTimelineFullScreen.value = false;
    return true;
  }

  isDeadlineModalVisible.value = false;
  return true;
});




// 摘要折叠逻辑
const expandedSummary = ref(false);
const toggleSummary = () => {
  expandedSummary.value = !expandedSummary.value; 
};

// 获取任务类型对应的图标
const getTaskTypeIcon = (itemType: string): string => {
  const iconMap: Record<string, string> = {
    'TASK': 'CheckSquare',
    'SCHEDULE': 'Calendar',
    'FILE': 'Paperclip'
  };
  return iconMap[itemType] || 'CheckSquare';
};

// 获取重要度等级对应的背景样式类
const getImportanceGradientClass = (percentage: number): string => {
  if (percentage >= 90) return 'bg-grad-red';
  if (percentage >= 70) return 'bg-grad-orange';
  if (percentage >= 50) return 'bg-grad-blue';
  return 'bg-grad-purple';
};

// 各种颜色的配置常量 (新增了新功能的 icon 配置)
const item = reactive({
	insights:{ key:"insights", white:"#ffffff", blue:"#2563eb" },
	clock:{ key:"history", white:"rgba(255,255,255,0.8)", gray:"#6b7280", red1:"#dc2626", orange:"#ea580c" },
	refresh:{ key:"refresh", color:"rgba(255,255,255,0.8)" },
	expand:{ key:"expand", color:"#ffffff" },
	shrink:{ key:"shrink", color:"#ffffff" },
	alert:{ key:"alert", red:"#ef4444", red1:"#dc2626" },
	file:{ key:"file", orange:"#ea580c", red1:"#dc2626", blue:"#2563eb", violet:"#9333ea", green:"#16a34a" },
	trendingup:{ key:"trendingup", blue:"#2563eb" },
	paperclip:{ key:"Paperclip", gray:"#6b7280" },
	chevronRight:{ key:"chevronRight", gray:"#9ca3af" },
  // 新增交互 Icon
  zap: { key:"Zap", orange:"#f97316" }, // 闪电：催办
  calendar: { key:"Calendar", blue:"#3b82f6" }, // 日历
  cloudDownload: { key:"cloudDownload", gray:"#4b5563" } // 云下载到本地
});

// 任务列表数据
const activeTasks = ref([
  {
    id: 1,
    title: '完成 PR #456 代码评审',
    platform: '微', platformBg: 'bg-green-100', platformText: 'text-green',
    timeText: '仅剩 2 小时', timeBg: 'bg-red-50', timeColor: 'text-red', iconColor: '#dc2626',
    group: '产品研发组',
    hasFile: false, fileCount: 0,
    borderClass: 'border-left-red',
    avatars: [{ name: '李', bg: 'bg-blue-500' }, { name: '王', bg: 'bg-purple-500' }],
    translateX: 0,
    isMoving: false
  },
  {
    id: 2,
    title: '审批最终设计素材',
    platform: '钉', platformBg: 'bg-blue-100', platformText: 'text-blue',
    timeText: '今天 17:00', timeBg: 'bg-orange-50', timeColor: 'text-orange', iconColor: '#ea580c',
    group: 'UI/UX 设计组',
    hasFile: true, fileCount: 3,
    borderClass: 'border-left-orange',
    avatars: [{ name: '张', bg: 'bg-orange-500' }],
    translateX: 0,
    isMoving: false
  }
]);

// 左滑交互逻辑
let startX = 0;
const SWIPE_THRESHOLD = -80; 

const onTouchStart = (e: any, index: number) => {
  startX = e.touches[0].clientX;
  activeTasks.value[index].isMoving = true;
};

const onTouchMove = (e: any, index: number) => {
  const currentX = e.touches[0].clientX;
  let deltaX = currentX - startX;
  if (deltaX > 0) deltaX = 0;
  if (deltaX < SWIPE_THRESHOLD) deltaX = SWIPE_THRESHOLD;

  if (activeTasks.value[index].translateX === SWIPE_THRESHOLD) {
     let closeDelta = currentX - startX;
     if (closeDelta > 0) {
       let newPos = SWIPE_THRESHOLD + closeDelta;
       if (newPos > 0) newPos = 0;
       activeTasks.value[index].translateX = newPos;
       return;
     }
  }
  activeTasks.value[index].translateX = deltaX;
};

const onTouchEnd = (index: number) => {
  activeTasks.value[index].isMoving = false;
  const currentTranslateX = activeTasks.value[index].translateX;
  if (currentTranslateX < SWIPE_THRESHOLD / 2) {
    activeTasks.value[index].translateX = SWIPE_THRESHOLD;
  } else {
    activeTasks.value[index].translateX = 0;
  }
};


</script>

<style scoped lang="scss">
/* --- 0. 基础颜色变量打底 --- */
.container {
  --gray-100: #f3f4f6; --gray-200: #e5e7eb; --gray-300: #d1d5db;
  --gray-500: #6b7280; --gray-600: #4b5563; --gray-700: #374151; --gray-900: #111827;
  --red-50: #fef2f2; --red-100: #fee2e2; --red-500: #ef4444; --red-600: #dc2626; --red-700: #b91c1c;
  --orange-50: #fff7ed; --orange-100: #ffedd5; --orange-400: #fb923c; --orange-500: #f97316; --orange-600: #ea580c; --orange-700: #c2410c;
  --yellow-500: #eab308;
  --green-50: #f0fdf4; --green-100: #dcfce7; --green-500: #22c55e; --green-600: #16a34a;
  --blue-50: #eff6ff; --blue-100: #dbeafe; --blue-500: #3b82f6; --blue-600: #2563eb; --blue-700: #1d4ed8;
  --purple-50: #faf5ff; --purple-100: #f3e8ff; --purple-500: #a855f7; --purple-600: #9333ea;
  --indigo-50: #eef2ff; --indigo-600: #4f46e5;
  --pink-50: #fdf2f8;
  
  padding: 16px; 
  padding-bottom: 100px; 
  min-height: 100vh;
}

/* --- 1. 核心布局与通用类 --- */
.icon-white { color: #ffffff; }
.flex-row { display: flex; flex-direction: row; align-items: center; }
.flex-between { display: flex; flex-direction: row; align-items: center; justify-content: space-between; }
.gap-3 { gap: 12px; }
.ml-1 { margin-left: 4px; }
.ml-2 { margin-left: 8px; }
.ml-auto { margin-left: auto; }
.flex-1 { flex: 1; }
.mb-3 { margin-bottom: 12px; display: block; }
.mt-1 { margin-top: 4px; }
.mt-2 { margin-top: 8px; }

/* 🚀 动画过渡：空状态淡入 */
.empty-text { 
  font-size: 14px; color: var(--gray-500); text-align: center; margin: 20px 0; display: block; 
  animation: fadeIn 0.5s ease-out;
}
@keyframes fadeIn {
  from { opacity: 0; transform: translateY(10px); }
  to { opacity: 1; transform: translateY(0); }
}

/* 🚀 动画过渡：卡片基础骨架添加悬浮反馈 */
.card { 
  background: #ffffff; border-radius: 16px; box-shadow: 0 4px 6px -1px rgba(0,0,0,0.05); overflow: hidden; 
  transition: box-shadow 0.3s ease, transform 0.3s cubic-bezier(0.16, 1, 0.3, 1);
}
.padding-card { padding: 16px; }

/* 基础文字与小徽章 */
.badge { padding: 2px 8px; border-radius: 4px; font-size: 12px; transition: background-color 0.2s; }
.badge-red-light { background: var(--red-100); }
.text-red { color: var(--red-700); font-weight: 500; }

/* --- 2. 头部信息 --- */
.header { padding-top: 16px; margin-bottom: 16px; }
.header-content { display: flex; justify-content: space-between; align-items: center; margin-bottom: 8px; }
.title { font-size: 24px; font-weight: bold; color: var(--gray-900); display: block; margin-bottom: 4px; }
.subtitle { font-size: 14px; color: var(--gray-600); }
.header-icon { 
  width: 48px; height: 48px; border-radius: 16px; 
  background: linear-gradient(135deg, var(--blue-500), var(--purple-600));
  display: flex; align-items: center; justify-content: center;
  box-shadow: 0 4px 6px -1px rgba(0,0,0,0.1);
  transition: transform 0.3s cubic-bezier(0.34, 1.56, 0.64, 1);
}
.header-icon:active { transform: scale(0.92); }

/* --- 3. AI 每日简报大卡片 --- */
.ai-card {
  background: linear-gradient(135deg, var(--blue-500), var(--purple-600), var(--indigo-600));
  padding: 20px; margin-bottom: 16px;
  box-shadow: 0 20px 25px -5px rgba(0,0,0,0.1);
  position: relative;
}
.blob { position: absolute; border-radius: 50%; background: rgba(255,255,255,0.1); filter: blur(40px); }
/* 🚀 动画过渡：背景光晕缓慢呼吸效果 */
@keyframes blobFloat {
  0% { transform: translate(0, 0) scale(1); }
  50% { transform: translate(10px, 15px) scale(1.05); }
  100% { transform: translate(0, 0) scale(1); }
}
.blob-1 { width: 128px; height: 128px; top: 0; right: 0; animation: blobFloat 8s infinite alternate ease-in-out; }
.blob-2 { width: 96px; height: 96px; bottom: 0; left: 0; animation: blobFloat 12s infinite alternate-reverse ease-in-out; }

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

/*动画过渡：毛玻璃面板切换动画 */
.glass-box { 
  background: rgba(255,255,255,0.1); backdrop-filter: blur(4px); border-radius: 12px; padding: 12px; margin-bottom: 12px;
  animation: slideDownFade 0.3s cubic-bezier(0.16, 1, 0.3, 1) forwards;
  transform-origin: top;
}
@keyframes slideDownFade {
  from { opacity: 0; transform: translateY(-10px) scaleY(0.95); }
  to { opacity: 1; transform: translateY(0) scaleY(1); }
}

.expanded { padding: 16px; }
.list-text { color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.8; }
.section { margin-bottom: 12px; }
.section-title { color: white; font-weight: 600; font-size: 14px; display: block; margin-bottom: 4px; }
.section-text { color: rgba(255,255,255,0.9); font-size: 14px; line-height: 1.5; }
.list-col { display: flex; flex-direction: column; gap: 6px; }
.list-item { color: rgba(255,255,255,0.9); font-size: 14px; }

/* 🚀 动画过渡：展开收起按钮响应 */
.toggle-btn { 
  display: flex; justify-content: space-between; align-items: center; 
  padding: 8px; border-radius: 4px; cursor: pointer;
  transition: background-color 0.2s ease, transform 0.1s;
}
.toggle-btn:active { background: rgba(255,255,255,0.15); transform: scale(0.98); }
.btn-text { color: white; font-size: 14px; font-weight: 500; }

.section-wrapper { margin-bottom: 20px; }
.section-header { display: flex; align-items: center; gap: 8px; margin-bottom: 12px; }
.section-heading { font-weight: 600; color: var(--gray-900); font-size: 16px;}

/* --- 4. 任务左滑样式 --- */
.task-list-v2 { display: flex; flex-direction: column; gap: 12px; overflow: hidden; }
.swipe-wrapper { position: relative; width: 100%; border-radius: 14px; overflow: hidden; background: var(--green-500); }
.swipe-action {
  position: absolute; right: 0; top: 0; bottom: 0; width: 80px; 
  display: flex; align-items: center; justify-content: center;
  border-radius: 14px;
}
.bg-green-500 { background: var(--green-500); }
.action-text { color: white; font-size: 13px; font-weight: bold; }

/* 🚀 动画过渡：任务卡片本尊阻尼与点击反馈 */
.v2-task-item {
  position: relative; z-index: 2;
  display: flex; align-items: center; padding: 14px 16px;
  background: #ffffff; border-radius: 14px;
  box-shadow: 0 2px 8px -2px rgba(0,0,0,0.03);
  border-left: 4px solid transparent; 
  /* transform过渡由动态style控制，此处仅增加颜色过渡 */
  transition: background-color 0.2s ease, box-shadow 0.2s ease;
}
.v2-task-item:active { background-color: #f9fafb; box-shadow: 0 1px 3px -1px rgba(0,0,0,0.05); }

.border-left-red { border-left-color: var(--red-500); }
.border-left-orange { border-left-color: var(--orange-500); }

.v2-content { flex: 1; display: flex; flex-direction: column; gap: 6px; min-width: 0; }
.v2-title-row { display: flex; align-items: center; gap: 8px; }
.v2-title { font-size: 15px; font-weight: 600; color: var(--gray-900); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; }

.v2-platform-icon { width: 18px; height: 18px; border-radius: 4px; display: flex; align-items: center; justify-content: center; flex-shrink: 0; }
.tiny-icon { font-size: 10px; font-weight: bold; }
.text-green { color: var(--green-600); }
.text-blue { color: var(--blue-600); }
.bg-green-100 { background: var(--green-100); }
.bg-blue-100 { background: var(--blue-100); }

.v2-meta-row { display: flex; align-items: center; font-size: 12px; }
.v2-time-badge { display: flex; align-items: center; padding: 2px 6px; border-radius: 4px; font-weight: 500; }
.bg-red-50 { background: var(--red-50); }
.bg-orange-50 { background: var(--orange-50); }
.text-orange { color: var(--orange-600); }
.v2-group-name { color: var(--gray-500); margin-left: 8px; position: relative; padding-left: 8px; }
.v2-group-name::before { content: "•"; position: absolute; left: 0; color: var(--gray-300); }

.v2-avatar-group { display: flex; align-items: center; margin-left: 12px; }
.v2-avatar { 
  width: 28px; height: 28px; border-radius: 50%; border: 2px solid #ffffff;
  display: flex; align-items: center; justify-content: center;
  color: #ffffff; font-size: 12px; font-weight: bold;
}
.avatar-overlap { margin-left: -10px; } 
.bg-blue-500 { background: var(--blue-500); }
.bg-purple-500 { background: var(--purple-500); }
.bg-orange-500 { background: var(--orange-500); }
.v2-attachment { display: flex; align-items: center; }
.text-gray { color: var(--gray-500); font-size: 12px; }


/* --- 📅 重构后的极简日历样式 --- */
.cal-header { display: flex; justify-content: space-between; align-items: center; margin-bottom: 16px; }
.cal-title-wrap { display: flex; align-items: center; }
.cal-nav { display: flex; align-items: center; gap: 12px; background: var(--gray-100); padding: 6px 12px; border-radius: 20px; }
.nav-btn { display: flex; align-items: center; justify-content: center; width: 28px; height: 28px; border-radius: 50%; transition: background 0.2s; cursor: pointer; }
.nav-btn:active { background: var(--gray-200); transform: scale(0.95); }
.month-label { font-size: 14px; font-weight: 600; color: var(--gray-700); min-width: 80px; text-align: center; }

.sleek-calendar-card { 
  background: #ffffff; padding: 20px; border-radius: 20px; 
  box-shadow: 0 1px 3px rgba(0, 0, 0, 0.08);
}

.calendar-header { display: grid; grid-template-columns: repeat(7, 1fr); margin-bottom: 12px; gap: 6px; }
.calendar-day-header { text-align: center; font-size: 13px; font-weight: 600; color: var(--gray-500); padding: 8px 0; }

.calendar-grid { display: grid; grid-template-columns: repeat(7, 1fr); gap: 6px; }
.cal-cell { 
  aspect-ratio: 1; display: flex; flex-direction: column; align-items: center; justify-content: flex-start;
  padding-top: 6px; border-radius: 12px; position: relative; cursor: pointer;
  transition: all 0.2s cubic-bezier(0.4, 0, 0.2, 1); background: transparent;
  border: 2px solid transparent;
}
.cell-num { font-size: 14px; font-weight: 500; color: var(--gray-900); z-index: 2; }

/* 交互状态 */
.cal-cell:active { transform: scale(0.92); }

/* 选中状态 */
.cal-cell.is-selected { border: 2px solid var(--blue-500); background: var(--blue-50); }

/* 今天状态 */
.cal-cell.is-today { 
  background: linear-gradient(135deg, var(--blue-500), var(--blue-600)); 
  box-shadow: 0 4px 10px rgba(37, 99, 235, 0.3);
  border: none;
}
.cal-cell.is-today .cell-num { color: #ffffff; font-weight: 600; }

/* 任务指示器 */
.task-dots { position: absolute; bottom: 6px; display: flex; gap: 3px; justify-content: center; }
.dot-indicator { width: 5px; height: 5px; border-radius: 50%; }
.dot-indicator.high { background: var(--red-500); box-shadow: 0 0 4px rgba(239, 68, 68, 0.5); }
.dot-indicator.medium { background: var(--orange-500); }
.dot-indicator.low { background: var(--green-500); }
.dot-indicator.muted { background: var(--gray-300); box-shadow: 0 0 4px rgba(156, 163, 175, 0.25); }

/* --- 📝 弹窗内重构的任务列表 --- */
.sleek-task-list { display: flex; flex-direction: column; gap: 12px; padding: 12px 0; }
.empty-state { display: flex; flex-direction: column; align-items: center; justify-content: center; padding: 30px 0; opacity: 0.7; }
.empty-text { font-size: 14px; color: var(--gray-500); text-align: center; }

.sleek-task-item { 
  display: flex; align-items: stretch; background: var(--gray-50); border-radius: 12px; 
  overflow: hidden; border: 1px solid var(--gray-100);
  transition: transform 0.2s ease, box-shadow 0.2s ease;
}
.sleek-task-item:active { transform: translateY(2px); box-shadow: none; }

.task-accent { width: 4px; flex-shrink: 0; }
.task-accent.bg-high { background: var(--red-500); }
.task-accent.bg-medium { background: var(--orange-500); }
.task-accent.bg-low { background: var(--green-500); }

.task-main { 
  flex: 1; padding: 14px 16px; display: flex; align-items: center; gap: 12px;
}
.task-title { font-size: 15px; font-weight: 500; color: var(--gray-900); flex: 1; }

/* --- 📁 升级版：今日收集的文件 (横向滚动画廊) --- */
.file-scroll-gallery { 
  display: flex; flex-direction: row; gap: 12px; 
  padding-bottom: 8px;
  white-space: nowrap; 
  scroll-behavior: smooth; /* 增加原生平滑滚动 */
}
.file-scroll-gallery ::-webkit-scrollbar { display: none; }

/* 🚀 动画过渡：文件卡片点击态反馈 */
.file-item { 
  width: 150px; flex-shrink: 0; display: inline-flex; flex-direction: column; 
  padding: 12px; border-radius: 12px; border: 1px solid transparent; 
  position: relative; 
  transition: transform 0.2s ease, box-shadow 0.2s ease, background-color 0.2s ease;
}
.file-item:active { transform: scale(0.97); }

.file-red-bg { background: linear-gradient(135deg, var(--red-50), white); border-color: var(--red-100); }
.file-blue-bg { background: linear-gradient(135deg, var(--blue-50), white); border-color: var(--blue-100); }
.file-purple-bg { background: linear-gradient(135deg, var(--purple-50), white); border-color: var(--purple-100); }
.file-green-bg { background: linear-gradient(135deg, var(--green-50), white); border-color: var(--green-100); }

/* 🚀 动画过渡：一键转存悬浮按钮弹动效果 */
.cloud-save-btn {
  position: absolute; right: 10px; top: 10px;
  width: 26px; height: 26px; border-radius: 50%;
  background: rgba(255, 255, 255, 0.9);
  box-shadow: 0 2px 4px rgba(0,0,0,0.08);
  display: flex; align-items: center; justify-content: center;
  z-index: 10; transition: transform 0.2s cubic-bezier(0.34, 1.56, 0.64, 1), background-color 0.2s;
}
.cloud-save-btn:active { transform: scale(0.8); background-color: var(--gray-100); }

.file-source-tag { display: flex; align-items: center; gap: 6px; padding-bottom: 8px; border-bottom: 1px solid rgba(0,0,0,0.03); }
.dot { width: 6px; height: 6px; border-radius: 50%; }
.bg-red { background: var(--red-500); }
.bg-blue { background: var(--blue-500); }
.bg-purple { background: var(--purple-500); }
.bg-green { background: var(--green-500); }
.source-name { font-size: 11px; color: var(--gray-600); font-weight: 500; }

.icon-square-sm { 
  width: 36px; height: 36px; border-radius: 8px; 
  display: flex; align-items: center; justify-content: center; 
}
.bg-purple-100 { background: var(--purple-100); }
.bg-green-100 { background: var(--green-100); }

.file-name { font-size: 13px; font-weight: 600; color: var(--gray-900); white-space: nowrap; overflow: hidden; text-overflow: ellipsis; display: block; }
.file-meta { font-size: 11px; color: var(--gray-500); margin-top: 2px; }

/* --- 7. 底部系统提示 Banner --- */
.info-banner { 
    background: linear-gradient(to right, var(--blue-50), var(--purple-50));
    border: 1px solid var(--blue-100); border-radius: 16px; padding: 16px;
    transition: transform 0.3s ease;
}
.info-banner:active { transform: scale(0.98); }
.banner-title { font-size: 14px; color: var(--gray-900); font-weight: 600; margin-bottom: 4px; display: block;}
.banner-desc { font-size: 13px; color: var(--gray-600); line-height: 1.4; }
</style>
