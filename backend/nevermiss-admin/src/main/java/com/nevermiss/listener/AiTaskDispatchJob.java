package com.nevermiss.listener;

import com.nevermiss.model.dto.AiBatchRequestDTO;
import com.nevermiss.model.entity.AiMessageItem;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.entity.HistoryTask;
import com.nevermiss.model.entity.RawMessage;
import com.nevermiss.service.AiHttpClientService;
import com.nevermiss.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * AI 任务调度引擎
 * 职责：
 * 充当缓冲地带，解决“飞书推消息极快”与“AI处理极慢”的速度不匹配问题。
 * 定时收割未处理的消息，按群组打包，组装上下文。
 * 将组装好的多模态数据包，异步派发给 Python FastAPI 引擎。
 */
@Component
public class AiTaskDispatchJob {

    @Autowired
    private GroupService groupService;

    @Autowired
    private AiHttpClientService aiHttpClientService;

    /**
     * 时间片调度：每 30 秒执行一次“收割”
     * （生产环境如果群聊极度活跃，可适当缩短；如果为了省 Token，可延长至 3-5 分钟攒大波消息）
     */
    @Scheduled(fixedRate = 30000)
    public void dispatchPendingMessages() {
        // 【捞取数据】从 MySQL (raw_message) 获取所有状态为 0 (待处理) 的消息
        List<RawMessage> pendingMessages = groupService.getPendingMessages();
        List<ExtractedItem> notFinishedItems = groupService.getPendingExtractedItems();
        if (pendingMessages.isEmpty()) {
            return; // 没活干，直接休息，不消耗任何资源
        }
        // 【核心聚合】使用 Java 8 Stream 瞬间完成按 groupId 的分组
        // 这一步是 AI 能够理解“群聊上下文”的关键，同一群的消息必须在一个 Prompt 里喂给大模型
        Map<Long, List<RawMessage>> groupedMessages = pendingMessages.stream()
                .collect(Collectors.groupingBy(RawMessage::getGroupId));
        Map<Long, List<ExtractedItem>> groupedItems = notFinishedItems.stream()
                .collect(Collectors.groupingBy(ExtractedItem::getGroupId));


        //【分发排队】遍历每个群组的消息包
        for (Map.Entry<Long, List<RawMessage>> entry : groupedMessages.entrySet()) {
            Long groupId = entry.getKey();
            // 获取该群组下的所有为 0 (待处理) 的原始信息
            List<RawMessage> groupMsgs = entry.getValue();
            // 获取该群组下已经总结，但是没有完成的任务
            List<ExtractedItem> groupItems = groupedItems.get(groupId);

            // 组装发给 Python 端的强类型 DTO
            AiBatchRequestDTO requestDTO = buildRequestDto(groupId, groupMsgs,groupItems);

            //【防并发死锁核心】在异步调用前，立刻将这批消息状态更新为 1 (处理中)
            // 绝对防止下一个 30秒 调度时，这批消息被重复捞起，导致大模型重复消费！
            groupService.updateProcessedStatus(groupMsgs, 1);
            if (requestDTO.getExtractedItems() ==  null){
                //进行一个简单的初始化
                requestDTO.setExtractedItems(new java.util.ArrayList<>());
            }
            // 【异步脱壳】扔给专门的线程池去发送 HTTP 请求，绝不阻塞当前的 Scheduled 定时任务！
            aiHttpClientService.callPythonAgentAsync(requestDTO, groupMsgs);
        }
    }

    /**
     * 将数据库里的底层实体 (RawMessage) 翻译为 AI 容易理解的数据传输对象 (DTO)
     */
    private AiBatchRequestDTO buildRequestDto(Long groupId, List<RawMessage> groupMsgs, List<ExtractedItem> groupItems) {
        AiBatchRequestDTO dto = new AiBatchRequestDTO();
        dto.setGroupId(groupId);
        // 假设同一个群的 tenantId 是一致的，直接取第一条的即可
        dto.setTenantId(groupMsgs.getFirst().getTenantId());
        List<AiMessageItem> items = groupMsgs.stream().map(msg -> {
            AiMessageItem item = new AiMessageItem();
            item.setMsgId(msg.getMessageId());
            // 时间戳是 AI 判断“截止日期”和“任务紧急度”的绝对坐标
            item.setTime(msg.getCreatedAt().toString());
            // 真实姓名替换：把冰冷的 OpenId 换成真实姓名，让大模型知道“是谁在给谁派活”
            item.setSenderName(resolveSenderName(msg.getSenderOpenId()));
            //多模态能力注入：告诉 AI 这不仅是文本，还可能是文件或图片
            item.setMessageType(msg.getMessageType());
            item.setContent(msg.getText()); // 文本内容 (如果是图片/文件，此处可能是空或辅助描述)
            item.setImageKey(msg.getImageKey());
            item.setFileKey(msg.getFileKey());
            item.setFileName(msg.getFileName()); // AI 极度依赖文件名来判断文件价值
            // 上下文羁绊：如果是对某条消息的盖楼回复，带上它的父级 ID
            item.setParentId(msg.getParentId());
            return item;
        }).collect(Collectors.toList());
        if (groupItems != null && !groupItems.isEmpty()){
            // 历史任务注入：告诉 AI 这只是历史任务，而不是新任务
            List<HistoryTask> extractedItems = groupItems.stream().map(item -> {
                HistoryTask itemDto = new HistoryTask();
                itemDto.setId(item.getId());
                itemDto.setItemType(item.getItemType());
                itemDto.setTitle(item.getTitle());
                itemDto.setContent(item.getContent());
                itemDto.setPriority(item.getPriority());
                itemDto.setOwners(item.getOwners());
                itemDto.setDueTime(item.getDueTime());
                return itemDto;
            }).collect(Collectors.toList());
            dto.setExtractedItems(extractedItems);
        }
        dto.setMessages(items);
        return dto;
    }
    /**
     * 辅助方法：通过 OpenID 获取用户的真实姓名
     * (如果没有实名信息，则降级使用 OpenID 作为代号，防止 AI 丢失主体身份)
     */
    private String resolveSenderName(String openId) {
        String name = groupService.getUserNameByOpenId(openId);
        return (name == null || name.isBlank()) ? openId : name;
    }
}