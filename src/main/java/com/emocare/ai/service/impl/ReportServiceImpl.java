package com.emocare.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.entity.Report;
import com.emocare.ai.entity.User;
import com.emocare.ai.enums.ReportType;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.mapper.ReportMapper;
import com.emocare.ai.mapper.UserMapper;
import com.emocare.ai.prompt.PromptTemplateProvider;
import com.emocare.ai.service.ReportService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.concurrent.ThreadPoolTaskExecutor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;

/**
 * 报告生成服务实现
 */
@Slf4j
@Service
public class ReportServiceImpl implements ReportService {

    private static final Map<String, String> EMOTION_MAP = new LinkedHashMap<>();
    static {
        EMOTION_MAP.put("happy", "开心");
        EMOTION_MAP.put("joy", "愉悦");
        EMOTION_MAP.put("sad", "悲伤");
        EMOTION_MAP.put("angry", "愤怒");
        EMOTION_MAP.put("anger", "愤怒");
        EMOTION_MAP.put("anxious", "焦虑");
        EMOTION_MAP.put("fearful", "恐惧");
        EMOTION_MAP.put("fear", "恐惧");
        EMOTION_MAP.put("neutral", "平静");
        EMOTION_MAP.put("calm", "平静");
        EMOTION_MAP.put("surprised", "惊讶");
        EMOTION_MAP.put("disgusted", "厌恶");
    }

    private static String translateEmotion(String emotion) {
        if (emotion == null) {
            return emotion;
        }
        StringBuilder result = new StringBuilder();
        for (String part : emotion.split("\\+")) {
            String translated = EMOTION_MAP.getOrDefault(part.trim(), part.trim());
            result.append(translated).append("+");
        }
        return result.substring(0, result.length() - 1);
    }

    @Autowired
    private ReportMapper reportMapper;
    @Autowired
    private EmotionRecordMapper recordMapper;
    @Autowired
    private UserMapper userMapper;
    @Autowired
    private DeepSeekAdapter deepSeekAdapter;
    @Autowired
    private ThreadPoolTaskExecutor taskExecutor;
    @Autowired
    private PromptTemplateProvider promptProvider;

    @Override
    public Report generateWeeklyReport(Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusDays(7);
        return generateReport(userId, ReportType.WEEKLY, start, end);
    }

    @Override
    public Report generateMonthlyReport(Long userId) {
        LocalDate end = LocalDate.now();
        LocalDate start = end.minusMonths(1);
        return generateReport(userId, ReportType.MONTHLY, start, end);
    }

    @Override
    public List<Report> getUserReports(Long userId) {
        LambdaQueryWrapper<Report> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Report::getUserId, userId)
               .eq(Report::getIsDeleted, 0)
               .orderByDesc(Report::getCreateTime);
        return reportMapper.selectList(wrapper);
    }

    @Override
    public void generateAllUsersWeeklyReports() {
        List<User> users = getAllActiveUsers();
        log.info("开始为 {} 个用户生成周报", users.size());
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (User user : users) {
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    generateWeeklyReport(user.getId());
                } catch (Exception e) {
                    log.error("为用户 {} 生成周报失败", user.getId(), e);
                }
            }, taskExecutor));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("周报生成完成，共处理 {} 个用户", users.size());
    }

    @Override
    public void generateAllUsersMonthlyReports() {
        List<User> users = getAllActiveUsers();
        log.info("开始为 {} 个用户生成月报", users.size());
        List<CompletableFuture<Void>> futures = new ArrayList<>();
        for (User user : users) {
            futures.add(CompletableFuture.runAsync(() -> {
                try {
                    generateMonthlyReport(user.getId());
                } catch (Exception e) {
                    log.error("为用户 {} 生成月报失败", user.getId(), e);
                }
            }, taskExecutor));
        }
        CompletableFuture.allOf(futures.toArray(new CompletableFuture[0])).join();
        log.info("月报生成完成，共处理 {} 个用户", users.size());
    }

    private List<User> getAllActiveUsers() {
        LambdaQueryWrapper<User> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(User::getIsDeleted, 0);
        return userMapper.selectList(wrapper);
    }

    private Report generateReport(Long userId, ReportType type,
                                  LocalDate start, LocalDate end) {
        LambdaQueryWrapper<EmotionRecord> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(EmotionRecord::getUserId, userId)
               .ge(EmotionRecord::getCreateTime, start.atStartOfDay())
               .le(EmotionRecord::getCreateTime, end.atTime(23, 59, 59))
               .eq(EmotionRecord::getIsDeleted, 0);

        List<EmotionRecord> records = recordMapper.selectList(wrapper);

        Map<String, Integer> summary = analyzeEmotions(records);
        String trendAnalysis = generateTrendAnalysis(records, type, start, end);
        String advice = generateAdvice(summary, type, start, end);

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
        Map<String, Integer> translatedSummary = new LinkedHashMap<>();
        for (Map.Entry<String, Integer> entry : summary.entrySet()) {
            String chineseEmotion = translateEmotion(entry.getKey());
            translatedSummary.merge(chineseEmotion, entry.getValue(), Integer::sum);
        }
        return translatedSummary;
    }

    private String generateTrendAnalysis(List<EmotionRecord> records,
                                         ReportType type, LocalDate start, LocalDate end) {
        if (records.isEmpty()) {
            return "暂无数据";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        String period = start.format(formatter) + " 至 " + end.format(formatter);

        Map<String, String> vars = new HashMap<>();
        vars.put("period", period);
        vars.put("recordCount", String.valueOf(records.size()));
        vars.put("emotionDistribution", analyzeEmotions(records).toString());
        String prompt = promptProvider.render("report-trend-analysis", vars);

        try {
            return deepSeekAdapter.generateText(prompt);
        } catch (Exception e) {
            log.warn("DeepSeek 趋势分析失败，降级使用默认分析", e);
            return "情绪整体稳定，未出现明显波动";
        }
    }

    private String generateAdvice(Map<String, Integer> summary,
                                   ReportType type, LocalDate start, LocalDate end) {
        if (summary.isEmpty()) {
            return "建议继续保持良好的作息习惯，适当增加户外活动时间";
        }
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy年MM月dd日");
        String period = start.format(formatter) + " 至 " + end.format(formatter);

        Map<String, String> vars = new HashMap<>();
        vars.put("period", period);
        vars.put("emotionDistribution", summary.toString());
        String prompt = promptProvider.render("report-advice", vars);

        try {
            return deepSeekAdapter.generateText(prompt);
        } catch (Exception e) {
            log.warn("DeepSeek 建议生成失败，降级使用默认建议", e);
            return "建议继续保持良好的作息习惯，适当增加户外活动时间";
        }
    }
}