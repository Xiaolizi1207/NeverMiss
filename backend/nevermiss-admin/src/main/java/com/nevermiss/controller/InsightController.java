package com.nevermiss.controller;

import com.nevermiss.common.BusinessException;
import com.nevermiss.common.Result;
import com.nevermiss.common.enums.ErrorCodeEnum;
import com.nevermiss.model.dto.PageDTO;
import com.nevermiss.model.query.InsightQuery;
import com.nevermiss.model.vo.ExtractedItemVO;
import com.nevermiss.model.vo.InsightStatsVO;
import com.nevermiss.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequestMapping("/insight")
@RestController
public class InsightController {
    @Autowired
    private GroupService groupService;
    @GetMapping("/stats")
    public Result<InsightStatsVO> getStats(@RequestHeader("UserId") Long userId) {
        //查出当前登录用户订阅了哪些群的 AI 简报
        try{
            List<Long> groupIds = groupService.getMonitoringGroupIds(userId);

            if (groupIds.isEmpty()) {
                return Result.success(new InsightStatsVO(0L,0L,0L));
            }
            //获取这些群组的统计信息
            return Result.success(groupService.getStats(groupIds));
        } catch (Exception e) {
            throw new BusinessException(ErrorCodeEnum.PARAM_ERROR.getCode(), "参数错误");
        }

    }
    @GetMapping("/tasks/page")
    public Result<PageDTO<ExtractedItemVO>> getTaskPage(InsightQuery query) {
        List<Long> groupIds = groupService.getMonitoringGroupIds(query.getUserId());
        if (groupIds.isEmpty()) return Result.success(new PageDTO<>());
        return Result.success(groupService.queryInsightResultList(query,groupIds));
    }
}
