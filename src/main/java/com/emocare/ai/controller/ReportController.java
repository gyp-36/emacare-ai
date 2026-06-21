package com.emocare.ai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.ReportVO;
import com.emocare.ai.entity.Report;
import com.emocare.ai.mapper.ReportMapper;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.ReportService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告控制器
 */
@RestController
@RequestMapping("/api/report")
public class ReportController {

    private final ReportService reportService;
    private final ReportMapper reportMapper;

    public ReportController(ReportService reportService, ReportMapper reportMapper) {
        this.reportService = reportService;
        this.reportMapper = reportMapper;
    }

    @PostMapping("/weekly")
    public Result<ReportVO> generateWeeklyReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        Report report = reportService.generateWeeklyReport(userId);
        return Result.success("周报生成成功", toReportVO(report));
    }

    @PostMapping("/monthly")
    public Result<ReportVO> generateMonthlyReport() {
        Long userId = SecurityUtils.getCurrentUserId();
        Report report = reportService.generateMonthlyReport(userId);
        return Result.success("月报生成成功", toReportVO(report));
    }

    @GetMapping("/list")
    public Result<PageVO<ReportVO>> getReports(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        Long userId = SecurityUtils.getCurrentUserId();

        com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<Report> queryWrapper =
            new com.baomidou.mybatisplus.core.conditions.query.QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .orderByDesc("create_time");

        Page<Report> pageParam = new Page<>(page, size);
        Page<Report> reportPage = reportMapper.selectPage(pageParam, queryWrapper);

        List<ReportVO> voList = reportPage.getRecords().stream()
            .map(this::toReportVO)
            .collect(Collectors.toList());

        PageVO<ReportVO> pageVO = PageVO.of(
            reportPage.getCurrent(),
            reportPage.getSize(),
            reportPage.getTotal(),
            voList
        );

        return Result.pageVO(pageVO);
    }

    private ReportVO toReportVO(Report entity) {
        if (entity == null) return null;
        return ReportVO.builder()
            .id(entity.getId())
            .type(entity.getType())
            .periodStart(entity.getPeriodStart())
            .periodEnd(entity.getPeriodEnd())
            .emotionSummary(entity.getEmotionSummary())
            .trendAnalysis(entity.getTrendAnalysis())
            .advice(entity.getAdvice())
            .createTime(entity.getCreateTime())
            .build();
    }
}
