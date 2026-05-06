package com.nevermiss.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.entity.ExtractedItemFileRelation;
import com.nevermiss.model.entity.RawMessage;
import com.nevermiss.model.entity.SysFile;
import com.nevermiss.model.mapper.ExtractedItemFileRelationMapper;
import com.nevermiss.model.mapper.ExtractedItemMapper;
import com.nevermiss.model.mapper.SysFileMapper;
import com.nevermiss.service.SysFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 跨模态资产元数据管理服务 (资产纽带)
 * 职责：
 * 负责建立 AI 提取结果 (ExtractedItem) 与底层文件 (SysFile) 的双向羁绊。
 * 维护文件下载同步的“状态机” (待同步 -> 同步中 -> 成功/失败)。
 *  保证文件元数据入库的幂等性。
 */
@Service
public class SysFileServiceImpl implements SysFileService {

    @Autowired
    private SysFileMapper sysFileMapper;

    @Autowired
    private ExtractedItemFileRelationMapper relationMapper;

    @Autowired
    private ExtractedItemMapper extractedItemMapper;

    /**
     * 架构核心点：AI 结果与实体文件的“交收大厅”
     * 当 AI 从一堆聊天记录中提取出任务，且其中包含了文件引用时，通过此方法建立血缘关系。
     */
    @Override
    public void initializeFilesForExtractedItems(List<ExtractedItem> extractedItems, List<RawMessage> rawMessages) {
        if (extractedItems == null || extractedItems.isEmpty() || rawMessages == null || rawMessages.isEmpty()) {
            return;
        }

        // 性能优化神笔：O(N) 复杂度空间换时间
        // 如果这里直接使用双重 for 循环嵌套去匹配 sourceMsgId，复杂度将是 O(N^2)。
        // 转化为 Map 后，后续查询时间复杂度降为 O(1)，就算一个群一天有一万条消息也能瞬间秒杀！
        Map<String, RawMessage> rawMessageMap = new HashMap<>();
        for (RawMessage rawMessage : rawMessages) {
            rawMessageMap.put(rawMessage.getMessageId(), rawMessage);
        }

        // 遍历大模型提取出来的每一项任务/洞察
        for (ExtractedItem extractedItem : extractedItems) {
            if (extractedItem.getSourceMsgIds() == null || extractedItem.getSourceMsgIds().isEmpty()) {
                continue;
            }

            int fileCount = 0;
            // 顺藤摸瓜：遍历这个 AI 任务关联的所有原始消息 ID
            for (String sourceMsgId : extractedItem.getSourceMsgIds()) {
                RawMessage rawMessage = rawMessageMap.get(sourceMsgId);

                // 过滤掉纯文本消息，只处理带附件的资源型消息
                if (rawMessage == null || !rawMessage.isResourceMessage()) {
                    continue;
                }
                fileCount++;
                extractedItem.setFileCount(fileCount);

                //登记造册：保证文件在 sys_file 表中有记录，并打上“待下载”标签
                SysFile sysFile = findOrCreateSysFile(rawMessage, extractedItem.getId());

                //建立羁绊：写入关系表 (为后续前端展示“1个任务带着3个文件”提供数据支撑)
                createRelationIfAbsent(extractedItem.getId(), sysFile.getId());
            }

            // 更新任务实体上的“文件总数”冗余字段，方便前端卡片直接展示，不用每次都去 JOIN 查询
            if (fileCount > 0) {
                extractedItemMapper.updateFileCountById(extractedItem.getId(), fileCount);
            }
        }
    }

    // 状态机流转区：供FileSyncJob 定时任务调用
    @Override
    public List<SysFile> listPendingSyncFiles(int limit) {
        int pageSize = limit <= 0 ? 20 : limit;
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        // 0-待同步，按创建时间排队，保证先发的文件先下载
        wrapper.eq(SysFile::getSyncStatus, 0)
                .orderByAsc(SysFile::getCreatedAt)
                .last("LIMIT " + pageSize);
        return sysFileMapper.selectList(wrapper);
    }

    @Override
    public void markSyncing(Long sysFileId) {
        SysFile sysFile = new SysFile();
        sysFile.setId(sysFileId);
        sysFile.setSyncStatus(1); // 1-同步中 (锁定状态，防并发重复下载)
        sysFileMapper.updateById(sysFile);
    }

    @Override
    public void markSyncSuccess(Long sysFileId, String storagePath, String accessUrl, Long size) {
        SysFile sysFile = new SysFile();
        sysFile.setId(sysFileId);
        sysFile.setStoragePath(storagePath);
        sysFile.setAccessUrl(accessUrl); // 注入最终能访问的 S3 链接
        sysFile.setSyncStatus(2); // 2-成功
        sysFile.setFileSize(size);
        sysFileMapper.updateById(sysFile);
    }

    @Override
    public void markSyncFailed(Long sysFileId) {
        SysFile sysFile = new SysFile();
        sysFile.setId(sysFileId);
        sysFile.setSyncStatus(3); // 3-失败 (进入重试队列或死信池)
        sysFileMapper.updateById(sysFile);
    }

    /**
     * 查找或创建系统文件记录 (幂等操作)
     */
    private SysFile findOrCreateSysFile(RawMessage rawMessage, Long extractedItemId) {
        LambdaQueryWrapper<SysFile> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(SysFile::getMessageId, rawMessage.getMessageId());
        SysFile existing = sysFileMapper.selectOne(wrapper);

        // 如果文件已经存在（可能是之前别的 AI 任务已经关联过了，或者是二次重试）
        if (existing != null) {
            // 如果旧记录缺少关联的提取任务 ID，给它补上
            if (existing.getExtractedItemId() == null && extractedItemId != null) {
                existing.setExtractedItemId(extractedItemId);
                sysFileMapper.updateById(existing);
            }
            return existing;
        }

        // 全新文件：进行“胚胎”注册，等待 FileSyncJob 给它注入灵魂(真实文件流)
        SysFile sysFile = new SysFile();
        sysFile.setTenantId(rawMessage.getTenantId());
        sysFile.setGroupId(rawMessage.getGroupId());
        sysFile.setMessageId(rawMessage.getMessageId());
        sysFile.setExtractedItemId(extractedItemId);
        sysFile.setSenderOpenId(rawMessage.getSenderOpenId());
        sysFile.setPlatformType(rawMessage.getPlatformType());
        sysFile.setFileType(rawMessage.getMessageType());
        sysFile.setImageKey(rawMessage.getImageKey());
        sysFile.setFileKey(rawMessage.getFileKey());
        sysFile.setFileName(rawMessage.getFileName());

        // 核心触媒：设置状态为 0，这行代码就像是扣动了扳机，FileSyncJob 会立马捕捉到它并开始下载
        sysFile.setSyncStatus(0);
        sysFileMapper.insert(sysFile);
        return sysFile;
    }

    /**
     * 创建 AI 结果与文件的绑定关系 (幂等操作)
     */
    private void createRelationIfAbsent(Long extractedItemId, Long sysFileId) {
        LambdaQueryWrapper<ExtractedItemFileRelation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(ExtractedItemFileRelation::getExtractedItemId, extractedItemId)
                .eq(ExtractedItemFileRelation::getSysFileId, sysFileId);

        // 防重判断，避免唯一索引冲突报错
        if (relationMapper.selectOne(wrapper) != null) {
            return;
        }

        ExtractedItemFileRelation relation = new ExtractedItemFileRelation();
        relation.setExtractedItemId(extractedItemId);
        relation.setSysFileId(sysFileId);
        relation.setRelationType("ATTACHMENT"); // 为以后的“关联类型”拓展留足了后路
        relationMapper.insert(relation);
    }
}