package com.emocare.ai.controller;

import com.emocare.ai.dto.response.Result;
import com.emocare.ai.entity.Report;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 报告控制器
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @PostMapping("/weekly")
    public Result<Report> generateWeeklyReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        Report report = reportService.generateWeeklyReport(userId);
        return Result.success("周报生成成功", report);
    }

    @PostMapping("/monthly")
    public Result<Report> generateMonthlyReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        Report report = reportService.generateMonthlyReport(userId);
        return Result.success("月报生成成功", report);
    }

    @GetMapping("/list")
    public Result<List<Report>> getReports() {
        Long userId = SecurityUtils.getCurrentUserId();
        List<Report> reports = reportService.getUserReports(userId);
        return Result.success(reports);
    }
}