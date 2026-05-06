package com.nevermiss.controller;

import com.nevermiss.common.Result;
import com.nevermiss.model.dto.PageDTO;
import com.nevermiss.model.entity.ExtractedItem;
import com.nevermiss.model.query.HomeTodayKeyTaskQuery;
import com.nevermiss.model.query.HomeWorkScheduleQuery;
import com.nevermiss.model.vo.ExtractedItemVO;
import com.nevermiss.model.vo.FileInfoVO;
import com.nevermiss.service.GroupService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/home")
public class HomeController {

    // 今日关键任务
    @Autowired
    private GroupService groupService;
    @GetMapping("/key/task")
    public Result<PageDTO<ExtractedItemVO>> getExtractedItems(HomeTodayKeyTaskQuery query) { // 默认只查未结案的

        // TODO: 开发环境先从Json中获取，等到最后再从网关/Token拦截器获取真实用户ID
        PageDTO<ExtractedItemVO> items = groupService.queryExtractedItems(query);
        return Result.success(items);
    }
    // 工作日程
    @GetMapping("/work/schedule")
    public Result<List<ExtractedItemVO>> getWorkSchedule(HomeWorkScheduleQuery query) {
        List<ExtractedItemVO> items = groupService.queryWorkSchedule(query);
        return Result.success(items);
    }

    @GetMapping("/today/file")
    public Result<List<FileInfoVO>> getRecentFiles(HomeTodayKeyTaskQuery query) {
        List<Long> groupIds = groupService.getMonitoringGroupIds(query.getUserId());
        List<FileInfoVO> files = groupService.queryRecentFiles(groupIds);
        return Result.success(files);
    }

    @PostMapping("/download/file")
    public Result<String> downloadFile(@RequestParam Long fileId ) {
        // TODO: 后续加用户ID验证，这里就先不管，知道文件ID就能下载
        Long currentUserId = 1L;
        String url = groupService.downloadFile(fileId);
        return Result.success(url);
    }

//    @GetMapping("/brief-stats")
//    public Result<Map<String, Object>> getDailyBriefStats() {
//        Long currentUserId = 1L;
//        // 返回前端所需的核心数字，例如：
//        // {"urgentTaskCount": 3, "upcomingDeadlineCount": 2, "newFileCount": 5, "meetingCount": 1}
//        Map<String, Object> stats = groupService.getDailyBriefStats(currentUserId);
//        return Result.success(stats);
//    }
}
