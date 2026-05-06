package com.nevermiss.service.impl;

import cn.hutool.http.HttpUtil;
import cn.hutool.json.JSONArray;
import cn.hutool.json.JSONObject;
import cn.hutool.json.JSONUtil;
import com.nevermiss.model.dto.AiBatchRequestDTO;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.entity.RawMessage;
import com.nevermiss.service.AiHttpClientService;
import com.nevermiss.service.GroupService;
import com.nevermiss.service.SysFileService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * AI 引擎 HTTP 异步通信服务
 * 职责：
 * 作为 Java 与 Python FastAPI 之间的跨语言通信桥梁。
 * 隔离网络 I/O 阻塞：使用独立的线程池异步调用大模型，保护主调度线程。
 * 负责 AI 解析结果的落地入库，以及多模态资产（文件/图片）的关联。
 */
@Service
public class AiHttpClientServiceImpl implements AiHttpClientService {

    @Autowired
    private GroupService groupService;

    @Autowired
    private SysFileService sysFileService;

    /**
     * 核心架构设计：异步解耦
     * 指定 "aiExecutorPool" 专属线程池，防止大模型的长耗时请求耗尽 Spring 默认线程池。
     * * @param requestDTO 组装好的、富含多模态上下文的发送载荷
     * @param originalMsgs 这批数据对应的原始数据库记录（用于后期状态更新）
     */
    @Async("aiExecutorPool")
    @Override
    public void callPythonAgentAsync(AiBatchRequestDTO requestDTO, List<RawMessage> originalMsgs) {
        try {
            //序列化请求体并发送 HTTP POST (设置 30 秒超时，大模型需要耐心等待)
            String jsonPayload = JSONUtil.toJsonStr(requestDTO);
            String pythonApiUrl = "http://127.0.0.1:8000/api/analyze_group_messages";
            String responseStr = HttpUtil.post(pythonApiUrl, jsonPayload, 30000);
            System.out.println("Python response: " + responseStr);
            //TODO: 后续跟着总结类型的不同对数据库进行插入、更新以及修改状态
            // 解析 Python 引擎返回的 JSON (已剥离外壳的实体列表)
            List<ExtractedItem> extractedItems = parsePythonResponse(responseStr);

            if (!extractedItems.isEmpty()) {
                //补齐业务外键 (AI 引擎是无状态的，不关心外键，需 Java 侧补齐)
                for (ExtractedItem item : extractedItems) {
                    item.setGroupId(requestDTO.getGroupId());
                    item.setTenantId(requestDTO.getTenantId());
                }

                //将提取出的任务/日程/洞察 批量落库 biz_task (即 extracted_item 表)
                groupService.saveBatch(extractedItems);
                // 多模态资产绑定：将 AI 提取出的任务，与 sys_file 中的文件元数据进行关联绑定
                // 这样前端点击“任务”时，就能直接带出对应的“文件云盘链接”
                sysFileService.initializeFilesForExtractedItems(extractedItems, originalMsgs);
            }

            //形成完美闭环：将这批原始消息的状态标记为 2 (已处理)
            groupService.updateProcessedStatus(originalMsgs, 2);
            System.out.println("AI analysis completed for group: " + requestDTO.getGroupId());

        } catch (Exception e) {
            // 容错与死信机制：调用失败时标记为 3 (失败)。
            // 后续可通过定时任务或手动人工补偿，重新将状态 3 拨回 0 进入重试队列。
            System.err.println("Failed to call Python engine, group: " + requestDTO.getGroupId());
            groupService.updateProcessedStatus(originalMsgs, 3);
        }
    }

    /**
     * 剥洋葱式 JSON 解析，拦截“毒药消息”
     */
    private List<ExtractedItem> parsePythonResponse(String responseStr) {
        JSONObject responseObj = JSONUtil.parseObj(responseStr);
        JSONArray dataArray = responseObj.getJSONArray("data");

        // 防御机制：如果大模型判定该批次全为废话，返回了空数组，直接放行，切断重试死循环
        if (dataArray == null || dataArray.isEmpty()) {
            return new ArrayList<>();
        }

        // 自动驼峰映射：将 Python 的 snake_case 转为 Java 的 camelCase
        List<ExtractedItem> items = JSONUtil.toList(dataArray, ExtractedItem.class);

        // 数据清洗与兜底：防止后续在 foreach 或 stream 处理时报 NullPointerException
        for (ExtractedItem item : items) {
            if (item.getOwners() == null) {
                item.setOwners(Collections.emptyList());
            }
        }
        return items;
    }
}