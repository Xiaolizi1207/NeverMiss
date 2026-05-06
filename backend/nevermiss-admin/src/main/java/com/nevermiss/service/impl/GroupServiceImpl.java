package com.nevermiss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.nevermiss.common.BusinessException;
import com.nevermiss.common.enums.InsightFilterType;
import com.nevermiss.common.enums.ErrorCodeEnum;
import com.nevermiss.model.dto.GroupCreateDTO;
import com.nevermiss.model.dto.PageDTO;
import com.nevermiss.model.dto.RawMessageCreateDTO;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.entity.RawMessage;
import com.nevermiss.model.entity.SysGroup;
import com.nevermiss.model.entity.SysFile;
import com.nevermiss.common.enums.PlatformType;
import com.nevermiss.model.mapper.ExtractedItemMapper;
import com.nevermiss.model.mapper.RawMessageMapper;
import com.nevermiss.model.mapper.SysGroupMapper;
import com.nevermiss.model.mapper.SysFileMapper;
import com.nevermiss.model.mapper.SysUserGroupRelationMapper;
import com.nevermiss.model.mapper.SysUserMapper;
import com.nevermiss.model.query.HomeTodayKeyTaskQuery;
import com.nevermiss.model.query.HomeWorkScheduleQuery;
import com.nevermiss.model.query.InsightQuery;
import com.nevermiss.model.vo.ExtractedItemVO;
import com.nevermiss.model.vo.FileInfoVO;
import com.nevermiss.model.vo.GroupVO;
import com.nevermiss.model.vo.InsightStatsVO;
import com.nevermiss.service.GroupService;
import org.springframework.beans.BeanUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.YearMonth;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

import static com.nevermiss.common.enums.PlatformType.BUSINESSWECHAT;
import static com.nevermiss.common.enums.PlatformType.FEISHU;

/**
 * 群组业务实现类
 * 负责群组管理、原始消息存储、关键信息（任务/日程）提取及查询
 */
@Service
public class GroupServiceImpl implements GroupService {

    private static final DateTimeFormatter FILE_TIME_FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    @Autowired
    private SysGroupMapper sysGroupMapper;
    @Autowired
    private RawMessageMapper rawMessageMapper;
    @Autowired
    private SysUserGroupRelationMapper sysUserGroupRelationMapper;
    @Autowired
    private SysUserMapper sysUserMapper;
    @Autowired
    private ExtractedItemMapper extractedItemMapper;
    @Autowired
    private SysFileMapper sysFileMapper;

    /**
     * 创建新群组
     */
    @Override
    public Long createGroup(GroupCreateDTO groupCreateDTO) {
        SysGroup sysGroup = new SysGroup();
        BeanUtils.copyProperties(groupCreateDTO, sysGroup);
        sysGroup.setCreatedAt(LocalDateTime.now());
        sysGroup.setUpdatedAt(LocalDateTime.now());
        sysGroup.setId(null); // 确保主键由数据库生成
        sysGroupMapper.insert(sysGroup);
        return sysGroup.getId();
    }

    /**
     * 获取详情
     */
    @Override
    public GroupVO getGroupById(Long groupId) {
        SysGroup sysGroup = sysGroupMapper.selectById(groupId);
        if (sysGroup == null) {
            return null;
        }
        GroupVO groupVO = new GroupVO();
        BeanUtils.copyProperties(sysGroup, groupVO);
        return groupVO;
    }

    /**
     * 保存来自 IM 端的原始消息
     */
    @Override
    public Long saveMessage(RawMessageCreateDTO rawMessageCreateDTO) {
        RawMessage rawMessage = new RawMessage();
        BeanUtils.copyProperties(rawMessageCreateDTO, rawMessage);
        rawMessage.setCreatedAt(LocalDateTime.now());
        rawMessage.setUpdatedAt(LocalDateTime.now());
        rawMessageMapper.insert(rawMessage);
        return rawMessage.getId();
    }

    /**
     * 获取尚未被 AI 处理提取的消息列表
     */
    @Override
    public List<RawMessage> getPendingMessages() {
        return rawMessageMapper.getPendingMessages();
    }

    /**
     * 根据第三方平台 OpenId 换取系统用户名
     */
    @Override
    public String getUserNameByOpenId(String openId) {
        return sysUserMapper.getUserNameByOpenId(openId);
    }

    /**
     * 批量更新原始消息的处理状态（如：已提取、提取失败等）
     */
    @Override
    public void updateProcessedStatus(List<RawMessage> messages, int processed) {
        for (RawMessage message : messages) {
            rawMessageMapper.updateProcessedStatus(message.getId(), processed);
        }
    }

    /**
     * 批量保存从 AI 中提取出的任务/日程项
     */
    @Override
    public void saveBatch(List<ExtractedItem> extractedItems) {
        for (ExtractedItem extractedItem : extractedItems) {
            extractedItem.setCreatedAt(LocalDateTime.now());
            extractedItem.setUpdatedAt(LocalDateTime.now());
            extractedItemMapper.insert(extractedItem);
        }
    }

    /**
     * 获取用户正在监控的群组 ID 列表
     */
    @Override
    public List<Long> getMonitoringGroupIds(Long userId) {
        return sysUserGroupRelationMapper.getMonitoringGroupIds(userId);
    }

    /**
     * 获取洞察统计数据
     * 包括：今日新增、待办的高优先级任务、已处理统计
     */
    @Override
    public InsightStatsVO getStats(List<Long> groupIds) {
        InsightStatsVO stats = new InsightStatsVO();

        // 1. 统计今日新增
        LambdaQueryWrapper<ExtractedItem> todayWrapper = new LambdaQueryWrapper<>();
        todayWrapper.in(ExtractedItem::getGroupId, groupIds)
                .ge(ExtractedItem::getCreatedAt, LocalDate.now().atStartOfDay());
        stats.setTodayInsightCount(extractedItemMapper.selectCount(todayWrapper));

        // 2. 统计待处理的高优先级 (P0/P1)
        LambdaQueryWrapper<ExtractedItem> highPriorityWrapper = new LambdaQueryWrapper<>();
        highPriorityWrapper.in(ExtractedItem::getGroupId, groupIds)
                .in(ExtractedItem::getPriority, Arrays.asList("P0", "P1"))
                .eq(ExtractedItem::getStatus, 0); // 0 为未完成
        stats.setHighPriorityCount(extractedItemMapper.selectCount(highPriorityWrapper));

        // 3. 统计累计已处理
        LambdaQueryWrapper<ExtractedItem> processedWrapper = new LambdaQueryWrapper<>();
        processedWrapper.in(ExtractedItem::getGroupId, groupIds)
                .eq(ExtractedItem::getStatus, 1); // 1 为已完成
        stats.setProcessedMessageCount(extractedItemMapper.selectCount(processedWrapper));
        return stats;
    }

    /**
     * 洞察列表分页查询
     * 支持多种过滤类型：全部、截止日期排序、任务、紧急、文件、日程
     */
    @Override
    public PageDTO<ExtractedItemVO> queryInsightResultList(InsightQuery query, List<Long> groupIds) {
        InsightFilterType filterType = query.getFilterType() == null
                ? InsightFilterType.ALL
                : query.getFilterType();
        long current = (query.getCurrent() == null || query.getCurrent() <= 0) ? 1L : query.getCurrent();
        long size = (query.getSize() == null || query.getSize() <= 0) ? 10L : query.getSize();

        Page<ExtractedItem> page = new Page<>(current, size);
        LambdaQueryWrapper<ExtractedItem> queryWrapper = new LambdaQueryWrapper<>();

        // 基础条件：属于指定群组且状态为待处理
        queryWrapper.in(ExtractedItem::getGroupId, groupIds)
                .eq(ExtractedItem::getStatus, 0);

        // 动态过滤
        switch (filterType) {
            case DEADLINE: // 有截止日期的按时间正序（最近的在前）
                queryWrapper.isNotNull(ExtractedItem::getDueTime)
                        .orderByAsc(ExtractedItem::getDueTime);
                break;
            case TASK: // 过滤任务类型
                queryWrapper.eq(ExtractedItem::getItemType, "TASK");
                break;
            case URGENT: // 过滤高优先级
                queryWrapper.in(ExtractedItem::getPriority, "P0", "P1");
                break;
            case FILE: // 过滤文件
                queryWrapper.eq(ExtractedItem::getItemType, "FILE");
                break;
            case SCHEDULE: // 过滤日程
                queryWrapper.eq(ExtractedItem::getItemType, "SCHEDULE");
                break;
            case ALL:
            default: // 默认按创建时间倒序
                queryWrapper.orderByDesc(ExtractedItem::getCreatedAt);
                break;
        }

        Page<ExtractedItem> resultPage = extractedItemMapper.selectPage(page, queryWrapper);
        return PageDTO.create(resultPage, this::toExtractedItemVO);
    }

    /**
     * 首页：今日重点任务查询
     * 条件：P0级别 + 待完成 + 截止时间在今天之内
     */
    @Override
    public PageDTO<ExtractedItemVO> queryExtractedItems(HomeTodayKeyTaskQuery query) {
        long current = (query.getCurrent() == null || query.getCurrent() <= 0) ? 1L : query.getCurrent();
        long size = (query.getSize() == null || query.getSize() <= 0) ? 5L : query.getSize();

        List<Long> groupIds = getMonitoringGroupIds(query.getUserId());
        if (groupIds == null || groupIds.isEmpty()) {
            return PageDTO.empty(current, size);
        }

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        Page<ExtractedItem> page = new Page<>(current, size);
        LambdaQueryWrapper<ExtractedItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ExtractedItem::getGroupId, groupIds)
                .eq(ExtractedItem::getStatus, 0)
                .eq(ExtractedItem::getPriority, "P0")
                .ge(ExtractedItem::getDueTime, start) // >= 今天 00:00
                .lt(ExtractedItem::getDueTime, end)   // < 明天 00:00
                .orderByAsc(ExtractedItem::getDueTime)
                .orderByDesc(ExtractedItem::getCreatedAt);

        Page<ExtractedItem> resultPage = extractedItemMapper.selectPage(page, queryWrapper);
        return PageDTO.create(resultPage, this::toExtractedItemVO);
    }

    /**
     * 首页：工作计划查询
     * 根据指定日期获取当天的所有任务/日程
     */
    @Override
    public List<ExtractedItemVO> queryWorkSchedule(HomeWorkScheduleQuery query) {
        List<Long> groupIds = getMonitoringGroupIds(query.getUserId());
        if (groupIds == null || groupIds.isEmpty()) {
            return Collections.emptyList();
        }

        String normalizedDate = query.getDate().trim();
        LocalDateTime start;
        LocalDateTime end;

        if (normalizedDate.length() == 7) {
            YearMonth targetMonth = YearMonth.parse(normalizedDate);
            start = targetMonth.atDay(1).atStartOfDay();
            end = targetMonth.plusMonths(1).atDay(1).atStartOfDay();
        } else {
            LocalDate targetDate = LocalDate.parse(normalizedDate);
            start = targetDate.atStartOfDay();
            end = start.plusDays(1);
        }

        LambdaQueryWrapper<ExtractedItem> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(ExtractedItem::getGroupId, groupIds)
                .ge(ExtractedItem::getDueTime, start)
                .lt(ExtractedItem::getDueTime, end)
                .orderByAsc(ExtractedItem::getDueTime)
                .orderByDesc(ExtractedItem::getCreatedAt);

        return extractedItemMapper.selectList(queryWrapper).stream()
                .map(this::toExtractedItemVO)
                .collect(Collectors.toList());
    }

    @Override
    public List<FileInfoVO> queryRecentFiles(List<Long> groupIds) {
        if (groupIds == null || groupIds.isEmpty()) {
            return Collections.emptyList();
        }

        LocalDateTime start = LocalDate.now().atStartOfDay();
        LocalDateTime end = start.plusDays(1);

        LambdaQueryWrapper<SysFile> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.in(SysFile::getGroupId, groupIds)
                .ge(SysFile::getCreatedAt, start)
                .lt(SysFile::getCreatedAt, end)
                .eq(SysFile::getSyncStatus, 2)
                .orderByDesc(SysFile::getCreatedAt);

        return sysFileMapper.selectList(queryWrapper).stream()
                .map(this::toFileInfoVO)
                .collect(Collectors.toList());
    }

    @Override
    public String downloadFile(Long fileId) {
        if (fileId == null) {
            throw new BusinessException(ErrorCodeEnum.PARAM_ERROR.getCode(), "文件ID不能为空");
        }

        SysFile sysFile = sysFileMapper.selectById(fileId);
        if (sysFile == null) {
            throw new BusinessException(ErrorCodeEnum.PARAM_ERROR.getCode(), "文件不存在");
        }

        if (sysFile.getSyncStatus() == null || sysFile.getSyncStatus() != 2) {
            throw new BusinessException(ErrorCodeEnum.PARAM_ERROR.getCode(), "文件尚未同步完成，暂时无法下载");
        }

        if (sysFile.getAccessUrl() == null || sysFile.getAccessUrl().isBlank()) {
            throw new BusinessException(ErrorCodeEnum.SYSTEM_ERROR.getCode(), "文件下载地址不存在");
        }

        return sysFile.getAccessUrl();
    }

    /**
     * 获取待汇总总结的项（用于后台定时器触发总结逻辑）
     */
    @Override
    public List<ExtractedItem> getPendingExtractedItems() {
        return extractedItemMapper.getPendingSummaryTasks();
    }

    /**
     * 实体类转 VO 包装类
     * 补充业务描述字段：群组名、平台名称、任务状态说明、是否超期等
     */
    private ExtractedItemVO toExtractedItemVO(ExtractedItem item) {
        ExtractedItemVO vo = new ExtractedItemVO();
        BeanUtils.copyProperties(item, vo);

        vo.setTaskCreationTime(item.getCreatedAt());
        // 计算关联的消息数量（避免前端处理 null）
        vo.setMsgCount(item.getSourceMsgIds() == null ? 0 : item.getSourceMsgIds().size());
        vo.setDone(item.getStatus() == 1);
        vo.setStatusDesc(item.getStatus() == 0 ? "待处理" : "已处理");
        vo.setUrgent(item.isHighPriority());
        // 校验是否超期：有截止日期且早于当前时间
        vo.setExpired(item.getDueTime() != null && item.getDueTime().isBefore(LocalDateTime.now()));

        // 补充群组和平台信息
        vo.setGroupName(sysGroupMapper.selectNameById(item.getGroupId()));
        PlatformType platformType = sysGroupMapper.selectPlatformTypeById(item.getGroupId());

        if (platformType == null) {
            vo.setPlatformType("未知");
        } else {
            // 根据枚举获取友好描述
            switch (platformType) {
                case FEISHU:
                    vo.setPlatformType(FEISHU.getDesc());
                    break;
                case BUSINESSWECHAT:
                    vo.setPlatformType(BUSINESSWECHAT.getDesc());
                    break;
                default:
                    vo.setPlatformType("未知");
                    break;
            }
        }
        return vo;
    }

    private FileInfoVO toFileInfoVO(SysFile sysFile) {
        FileInfoVO vo = new FileInfoVO();
        vo.setId(sysFile.getId());
        vo.setName(sysFile.getFileName());
        vo.setSize(formatFileSize(sysFile.getFileSize()));
        vo.setGroupName(sysGroupMapper.selectNameById(sysFile.getGroupId()));
        vo.setType(sysFile.getFileType());
        if (sysFile.getCreatedAt() != null) {
            vo.setUploadTime(sysFile.getCreatedAt().format(FILE_TIME_FORMATTER));
        }
        return vo;
    }

    private String formatFileSize(Long fileSize) {
        if (fileSize == null || fileSize < 0) {
            return "--";
        }
        if (fileSize < 1024) {
            return fileSize + "B";
        }
        if (fileSize < 1024 * 1024) {
            return String.format("%.1fKB", fileSize / 1024.0);
        }
        if (fileSize < 1024L * 1024 * 1024) {
            return String.format("%.1fMB", fileSize / (1024.0 * 1024));
        }
        return String.format("%.1fGB", fileSize / (1024.0 * 1024 * 1024));
    }
}
