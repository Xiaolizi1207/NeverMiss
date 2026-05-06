package com.nevermiss.service;

import com.nevermiss.model.dto.GroupCreateDTO;
import com.nevermiss.model.dto.PageDTO;
import com.nevermiss.model.dto.RawMessageCreateDTO;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.entity.RawMessage;
import com.nevermiss.model.query.HomeTodayKeyTaskQuery;
import com.nevermiss.model.query.HomeWorkScheduleQuery;
import com.nevermiss.model.query.InsightQuery;
import com.nevermiss.model.vo.ExtractedItemVO;
import com.nevermiss.model.vo.FileInfoVO;
import com.nevermiss.model.vo.GroupVO;
import com.nevermiss.model.vo.InsightStatsVO;

import java.util.List;

public interface GroupService {
    Long createGroup(GroupCreateDTO groupCreateDTO);

    GroupVO getGroupById(Long groupId);

    Long saveMessage(RawMessageCreateDTO rawMessageCreateDTO);

    List<RawMessage> getPendingMessages();

    String getUserNameByOpenId(String openId);

    void updateProcessedStatus(List<RawMessage> messages, int processed);

    void saveBatch(List<ExtractedItem> extractedItems);

    List<Long> getMonitoringGroupIds(Long userId);

    InsightStatsVO getStats(List<Long> groupIds );

    PageDTO<ExtractedItemVO> queryInsightResultList(InsightQuery query, List<Long> groupId);

    PageDTO<ExtractedItemVO> queryExtractedItems(HomeTodayKeyTaskQuery query);

    List<ExtractedItemVO> queryWorkSchedule(HomeWorkScheduleQuery query);

    List<FileInfoVO> queryRecentFiles(List<Long> groupIds);

    String downloadFile(Long fileId);

    List<ExtractedItem> getPendingExtractedItems();




}
