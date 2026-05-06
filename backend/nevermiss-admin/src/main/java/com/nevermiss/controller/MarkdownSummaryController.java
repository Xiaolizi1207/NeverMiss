package com.nevermiss.controller;

import com.nevermiss.common.Result;
import com.nevermiss.model.dto.MarkdownSummaryGenerateDTO;
import com.nevermiss.model.vo.MarkdownSummaryVO;
import com.nevermiss.service.MarkdownSummaryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/markdown")
public class MarkdownSummaryController {

    @Autowired
    private MarkdownSummaryService markdownSummaryService;

    @GetMapping("/daily")
    public Result<List<MarkdownSummaryVO>> listDailySummaries(
            @RequestHeader("UserId") Long userId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(markdownSummaryService.listDailySummaries(userId, date));
    }

    @GetMapping("/daily/{groupId}")
    public Result<MarkdownSummaryVO> getDailySummary(
            @PathVariable Long groupId,
            @RequestParam("tenantId") String tenantId,
            @RequestParam(value = "date", required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return Result.success(markdownSummaryService.getDailySummary(tenantId, groupId, date));
    }

    @PostMapping("/daily/generate")
    public Result<MarkdownSummaryVO> generateDailySummary(@RequestBody MarkdownSummaryGenerateDTO request) {
        return Result.success(markdownSummaryService.generateDailySummary(request));
    }
}
