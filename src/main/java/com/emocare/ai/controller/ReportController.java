package com.emocare.ai.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.dto.request.ReportListRequest;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.ReportVO;
import com.emocare.ai.entity.Report;
import com.emocare.ai.mapper.ReportMapper;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.ReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 报告控制器
 */
@RestController
@RequestMapping("/report")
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
    public Result<PageVO<ReportVO>> getReports(ReportListRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

       QueryWrapper<Report> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);

        // 按类型过滤：1=周报, 2=月报
        if (request.getType() != null) {
            queryWrapper.eq("type", request.getType());
        }

        // 按时间范围过滤（periodStart ~ periodEnd）
        if (request.getPeriodStart() != null && !request.getPeriodStart().isEmpty()) {
            queryWrapper.apply("period_start >= {0}::date", request.getPeriodStart());
        }
        if (request.getPeriodEnd() != null && !request.getPeriodEnd().isEmpty()) {
            queryWrapper.apply("period_end <= {0}::date", request.getPeriodEnd());
        }

        // 按创建时间过滤（日期范围查询，使用 PostgreSQL 类型转换）
        if (request.getCreateTime() != null && !request.getCreateTime().isEmpty()) {
            queryWrapper.apply("create_time >= {0}::timestamp", request.getCreateTime() + " 00:00:00");
            queryWrapper.apply("create_time <= {0}::timestamp", request.getCreateTime() + " 23:59:59");
        }

        // 关键词模糊匹配（emotionSummary、trendAnalysis、advice）
        if (request.getKeyword() != null && !request.getKeyword().isEmpty()) {
            queryWrapper.and(wrapper -> wrapper
                .like("emotion_summary", request.getKeyword())
                .or()
                .like("trend_analysis", request.getKeyword())
                .or()
                .like("advice", request.getKeyword())
            );
        }

        queryWrapper.orderByDesc("create_time");

        Page<Report> pageParam = new Page<>(request.getPage(), request.getSize());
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

    @GetMapping("/{id}")
    public Result<ReportVO> getReportById(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Report report = reportMapper.selectById(id);
        if (report == null || !userId.equals(report.getUserId())) {
            return Result.error(404, "报告不存在或无权访问");
        }
        return Result.success(toReportVO(report));
    }

    private ReportVO toReportVO(Report entity) {
        if (entity == null) return null;
        String emotionSummaryJson = null;
        if (entity.getEmotionSummary() != null) {
            try {
                emotionSummaryJson = new ObjectMapper().writeValueAsString(entity.getEmotionSummary());
            } catch (Exception e) {
                emotionSummaryJson = null;
            }
        }
        return ReportVO.builder()
            .id(entity.getId())
            .type(entity.getType())
            .periodStart(entity.getPeriodStart())
            .periodEnd(entity.getPeriodEnd())
            .emotionSummary(emotionSummaryJson)
            .trendAnalysis(entity.getTrendAnalysis())
            .advice(entity.getAdvice())
            .createTime(entity.getCreateTime())
            .build();
    }
}
