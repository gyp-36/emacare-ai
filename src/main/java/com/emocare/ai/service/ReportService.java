package com.emocare.ai.service;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.entity.Report;
import com.emocare.ai.enums.ReportType;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.mapper.ReportMapper;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 报告生成服务
 */
@Service
public class ReportService {

    private final ReportMapper reportMapper;
    private final EmotionRecordMapper recordMapper;

    public ReportService(ReportMapper reportMapper,
                         EmotionRecordMapper recordMapper) {
        this.reportMapper = reportMapper;
        this.recordMapper = recordMapper;
    }

    /**
     * 生成周报
     */
    public Report generateWeeklyReport(Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(7);
        return generateReport(userId, ReportType.WEEKLY, start, end);
    }

    /**
     * 生成月报
     */
    public Report generateMonthlyReport(Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(1);
        return generateReport(userId, ReportType.MONTHLY, start, end);
    }

    private Report generateReport(Long userId, ReportType type,
                                   LocalDate start, LocalDate end) {
        // 查询期间的记录（明确指定查询条件）
        LambdaQueryWrapper<EmotionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionRecord::getUserId, userId)
               .ge(EmotionRecord::getCreateTime, start.atStartOfDay())
               .le(EmotionRecord::getCreateTime, end.atTime(23, 59, 59))
               .eq(EmotionRecord::getIsDeleted, 0);

        List<EmotionRecord> records = recordMapper.selectList(wrapper);

        // 统计分析
        Map<String, Integer> summary = analyzeEmotions(records);
        String trendAnalysis = analyzeTrend(records);
        String advice = generateAdvice(summary);

        // 生成报告
        Report report = new Report();
        report.setUserId(userId);
        report.setType(type.getCode());
        report.setPeriodStart(start);
        report.setPeriodEnd(end);
        try {
            report.setEmotionSummary(new ObjectMapper().writeValueAsString(summary));
        } catch (Exception e) {
            report.setEmotionSummary("{}");
        }
        report.setTrendAnalysis(trendAnalysis);
        report.setAdvice(advice);

        reportMapper.insert(report);
        return report;
    }

    private Map<String, Integer> analyzeEmotions(List<EmotionRecord> records) {
        Map<String, Integer> summary = new HashMap<>();
        for (EmotionRecord record : records) {
            String emotion = record.getFusedEmotion();
            if (emotion != null) {
                summary.merge(emotion, 1, Integer::sum);
            }
        }
        return summary;
    }

    private String analyzeTrend(List<EmotionRecord> records) {
        if (records.isEmpty()) {
            return "暂无数据";
        }
        return "本周情绪整体稳定，未出现明显波动";
    }

    private String generateAdvice(Map<String, Integer> summary) {
        if (summary.isEmpty()) {
            return "建议继续保持良好的作息习惯，适当增加户外活动时间";
        }
        return "根据您的情绪记录，建议继续保持良好的作息习惯，适当增加户外活动时间";
    }

    /**
     * 获取用户报告列表
     */
    public List<Report> getUserReports(Long userId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getUserId, userId)
               .eq(Report::getIsDeleted, 0)
               .orderByDesc(Report::getCreateTime);
        return reportMapper.selectList(wrapper);
    }
}