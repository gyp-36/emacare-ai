package com.emocare.ai.service.impl;

import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.Report;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.ReportMapper;
import com.emocare.ai.service.SessionSummaryService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.DoubleSummaryStatistics;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 会话汇总服务实现
 */
@Slf4j
@Service
public class SessionSummaryServiceImpl implements SessionSummaryService {

    private final ConversationMessageMapper messageMapper;
    private final ConversationMapper conversationMapper;
    private final ReportMapper reportMapper;
    private final ObjectMapper objectMapper;

    public SessionSummaryServiceImpl(ConversationMessageMapper messageMapper,
                                    ConversationMapper conversationMapper,
                                    ReportMapper reportMapper) {
        this.messageMapper = messageMapper;
        this.conversationMapper = conversationMapper;
        this.reportMapper = reportMapper;
        this.objectMapper = new ObjectMapper();
    }

    @Override
    public Report generateSessionSummary(Long conversationId) {
        log.info("生成会话汇总: conversationId={}", conversationId);

        // 1. 查询该会话所有消息
        List<ConversationMessage> messages = messageMapper.selectByConversationId(conversationId);

        if (messages.isEmpty()) {
            log.warn("会话 {} 没有消息，跳过汇总", conversationId);
            return null;
        }

        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            log.warn("会话 {} 不存在", conversationId);
            return null;
        }

        // 2. 统计情绪分布
        Map<String, Long> emotionStats = messages.stream()
            .filter(m -> m.getEmotionType() != null && !m.getEmotionType().isEmpty())
            .collect(Collectors.groupingBy(
                ConversationMessage::getEmotionType,
                Collectors.counting()
            ));

        // 3. 计算风险指标
        DoubleSummaryStatistics riskStats = messages.stream()
            .filter(m -> m.getRiskLevel() != null)
            .mapToDouble(m -> m.getRiskLevel())
            .summaryStatistics();

        // 4. 统计知识库命中次数
        long knowledgeHitCount = messages.stream()
            .filter(m -> "KNOWLEDGE".equals(m.getAnalysisSource()))
            .count();

        long aiCallCount = messages.stream()
            .filter(m -> "AI".equals(m.getAnalysisSource()))
            .count();

        // 5. 确定主导情绪
        String dominantEmotion = emotionStats.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("unknown");

        // 6. 计算情绪占比
        long total = messages.size();
        Map<String, Double> emotionRatio = new HashMap<>();
        emotionStats.forEach((k, v) -> emotionRatio.put(k, (double) v / total));

        // 7. 生成趋势分析
        String trendAnalysis = generateTrendAnalysis(emotionStats, riskStats);

        // 8. 生成建议
        String advice = generateAdvice(dominantEmotion, riskStats.getAverage());

        // 9. 构建报告
        Report report = new Report();
        report.setUserId(conversation.getUserId());
        report.setType(0);  // 会话报告
        report.setPeriodStart(conversation.getCreateTime().toLocalDate());
        report.setPeriodEnd(LocalDateTime.now().toLocalDate());

        // 序列化为 JSON
        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalMessages", total);
            summary.put("knowledgeHitCount", knowledgeHitCount);
            summary.put("aiCallCount", aiCallCount);
            summary.put("emotionDistribution", emotionRatio);
            summary.put("dominantEmotion", dominantEmotion);
            summary.put("avgRiskScore", riskStats.getAverage());
            summary.put("maxRiskScore", riskStats.getMax());
            summary.put("emotionCount", emotionStats);
            report.setEmotionSummary(objectMapper.writeValueAsString(summary));
        } catch (Exception e) {
            log.error("序列化情绪统计失败", e);
        }

        report.setTrendAnalysis(trendAnalysis);
        report.setAdvice(advice);

        reportMapper.insert(report);

        log.info("会话 {} 汇总完成: emotion={}, riskAvg={}",
            conversationId, dominantEmotion, riskStats.getAverage());

        return report;
    }

    @Override
    public Report generateCustomSummary(Long userId, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("生成自定义汇总: userId={}, start={}, end={}", userId, startTime, endTime);

        // 查询时间范围内的消息
        List<ConversationMessage> messages = messageMapper.selectByUserIdAndTimeRange(
            userId, startTime, endTime);

        if (messages.isEmpty()) {
            log.warn("用户 {} 在指定时间范围内没有消息", userId);
            return null;
        }

        // 统计
        Map<String, Long> emotionStats = messages.stream()
            .filter(m -> m.getEmotionType() != null && !m.getEmotionType().isEmpty())
            .collect(Collectors.groupingBy(
                ConversationMessage::getEmotionType,
                Collectors.counting()
            ));

        DoubleSummaryStatistics riskStats = messages.stream()
            .filter(m -> m.getRiskLevel() != null)
            .mapToDouble(m -> m.getRiskLevel())
            .summaryStatistics();

        String dominantEmotion = emotionStats.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("unknown");

        // 构建报告
        Report report = new Report();
        report.setUserId(userId);
        report.setType(0);  // 自定义报告
        report.setPeriodStart(startTime.toLocalDate());
        report.setPeriodEnd(endTime.toLocalDate());

        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalMessages", messages.size());
            summary.put("emotionDistribution", emotionStats);
            summary.put("dominantEmotion", dominantEmotion);
            summary.put("avgRiskScore", riskStats.getAverage());
            summary.put("maxRiskScore", riskStats.getMax());
            report.setEmotionSummary(objectMapper.writeValueAsString(summary));
        } catch (Exception e) {
            log.error("序列化情绪统计失败", e);
        }

        report.setTrendAnalysis(generateTrendAnalysis(emotionStats, riskStats));
        report.setAdvice(generateAdvice(dominantEmotion, riskStats.getAverage()));

        reportMapper.insert(report);

        return report;
    }

    @Override
    public EmotionStats getSessionEmotionStats(Long conversationId) {
        List<ConversationMessage> messages = messageMapper.selectByConversationId(conversationId);

        EmotionStats stats = new EmotionStats();
        stats.setTotalMessages(messages.size());

        stats.setKnowledgeHitCount(messages.stream()
            .filter(m -> "KNOWLEDGE".equals(m.getAnalysisSource()))
            .count());

        stats.setAiCallCount(messages.stream()
            .filter(m -> "AI".equals(m.getAnalysisSource()))
            .count());

        Map<String, Long> emotionStats = messages.stream()
            .filter(m -> m.getEmotionType() != null && !m.getEmotionType().isEmpty())
            .collect(Collectors.groupingBy(
                ConversationMessage::getEmotionType,
                Collectors.counting()
            ));
        stats.setEmotionDistribution(emotionStats);

        stats.setDominantEmotion(emotionStats.entrySet().stream()
            .max(Map.Entry.comparingByValue())
            .map(Map.Entry::getKey)
            .orElse("unknown"));

        DoubleSummaryStatistics riskStats = messages.stream()
            .filter(m -> m.getRiskLevel() != null)
            .mapToDouble(m -> m.getRiskLevel())
            .summaryStatistics();
        stats.setAvgRiskScore(riskStats.getAverage());
        stats.setMaxRiskScore(riskStats.getMax());

        return stats;
    }

    /**
     * 生成趋势分析文本
     */
    private String generateTrendAnalysis(Map<String, Long> emotionStats,
                                        DoubleSummaryStatistics riskStats) {
        StringBuilder analysis = new StringBuilder();

        // 情绪趋势
        long positive = emotionStats.getOrDefault("happy", 0L) +
                       emotionStats.getOrDefault("calm", 0L);
        long negative = emotionStats.getOrDefault("sad", 0L) +
                       emotionStats.getOrDefault("anxious", 0L) +
                       emotionStats.getOrDefault("angry", 0L);

        if (positive > negative) {
            analysis.append("您的情绪整体偏正面。");
        } else if (negative > positive) {
            analysis.append("近期您的情绪较为波动，需要关注。");
        } else {
            analysis.append("您的情绪相对平稳。");
        }

        // 风险趋势
        if (riskStats.getAverage() >= 70) {
            analysis.append(" 平均风险分数较高，建议寻求专业帮助。");
        } else if (riskStats.getAverage() >= 40) {
            analysis.append(" 风险分数中等，建议保持关注。");
        } else {
            analysis.append(" 风险分数在正常范围内。");
        }

        return analysis.toString();
    }

    /**
     * 生成建议文本
     */
    private String generateAdvice(String dominantEmotion, double avgRisk) {
        return switch (dominantEmotion) {
            case "happy" -> "继续保持积极的心态，可以尝试记录每天的开心时刻。";
            case "sad" -> "建议多与朋友交流，尝试做一些让您感到放松的活动。";
            case "anxious" -> "可以尝试深呼吸放松，或进行冥想练习。";
            case "angry" -> "建议暂时离开让您感到愤怒的环境，进行一些舒缓的活动。";
            case "calm" -> "保持良好的生活节奏，注意身心健康。";
            default -> avgRisk >= 70 ? "建议您咨询专业心理医生。" : "继续关注自己的情绪变化。";
        };
    }
}
