package com.emocare.ai.service.impl;

import com.emocare.ai.chain.EmotionChain;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.Report;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.ReportMapper;
import com.emocare.ai.service.SessionSummaryService;
import com.emocare.ai.template.TextComfortGenerator;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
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

    private static final int MAX_RECENT_MESSAGES = 10;
    private static final int MAX_TEXT_LENGTH = 2000;

    @Autowired
    private ConversationMessageMapper messageMapper;
    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private ReportMapper reportMapper;
    private final ObjectMapper objectMapper = new ObjectMapper();
    @Autowired
    private EmotionChain emotionChain;
    @Autowired
    private TextComfortGenerator comfortGenerator;

    @Override
    public Report generateSessionSummary(Long conversationId) {
        log.info("生成会话汇总: conversationId={}", conversationId);

        Conversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null) {
            log.warn("会话 {} 不存在", conversationId);
            return null;
        }

        List<ConversationMessage> messages = messageMapper.selectByConversationId(conversationId);
        if (messages.isEmpty()) {
            log.warn("会话 {} 没有消息，跳过汇总", conversationId);
            return null;
        }

        // 调用 EmotionChain 进行深度分析
        EmotionContext result = analyzeByChain(conversation, messages);

        // 统计情绪分布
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
        report.setUserId(conversation.getUserId());
        report.setType(0);  // 会话报告
        report.setPeriodStart(conversation.getCreateTime().toLocalDate());
        report.setPeriodEnd(LocalDateTime.now().toLocalDate());

        try {
            Map<String, Object> summary = new HashMap<>();
            summary.put("totalMessages", messages.size());
            summary.put("aiCallCount", messages.size());
            summary.put("emotionDistribution", emotionStats);
            summary.put("dominantEmotion", dominantEmotion);
            summary.put("avgRiskScore", riskStats.getAverage());
            summary.put("maxRiskScore", riskStats.getMax());
            summary.put("emotionCount", emotionStats);
            // 深度分析结果（来自 EmotionChain）
            summary.put("analysisEmotion", result.getFusedEmotion());
            summary.put("analysisRiskLevel", result.getRiskLevel() != null ? result.getRiskLevel().getCode() : null);
            summary.put("analysisConfidence", result.getTextResult() != null ? result.getTextResult().getConfidence() : null);
            summary.put("riskScore", result.getRiskScore());
            summary.put("attentionPoints", result.getAttentionPoints());
            summary.put("trendKeywords", result.getTrendKeywords());
            report.setEmotionSummary(objectMapper.writeValueAsString(summary));
        } catch (Exception e) {
            log.error("序列化情绪统计失败", e);
        }

        report.setTrendAnalysis(generateTrendAnalysis(emotionStats, riskStats, dominantEmotion));
        report.setAdvice(comfortGenerator.getAdvice());

        reportMapper.insert(report);

        log.info("会话 {} 汇总完成: emotion={}, riskAvg={}",
            conversationId, dominantEmotion, riskStats.getAverage());

        return report;
    }

    @Override
    public Report generateCustomSummary(Long userId, Long conversationId, LocalDateTime startTime, LocalDateTime endTime) {
        log.info("生成自定义汇总: userId={}, conversationId={}, start={}, end={}", userId, conversationId, startTime, endTime);

        List<ConversationMessage> messages;
        Conversation conversation = null;
        if (conversationId != null) {
            conversation = conversationMapper.selectById(conversationId);
            messages = messageMapper.selectByUserIdAndConversationIdAndTimeRange(
                userId, conversationId, startTime, endTime);
        } else {
            messages = messageMapper.selectByUserIdAndTimeRange(userId, startTime, endTime);
        }

        if (messages.isEmpty()) {
            log.warn("用户 {} 在指定时间范围内没有消息", userId);
            return null;
        }

        // 调用 EmotionChain 进行深度分析
        EmotionContext result = analyzeByChain(conversation, messages);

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
            // 深度分析结果（来自 EmotionChain）
            summary.put("analysisEmotion", result.getFusedEmotion());
            summary.put("analysisRiskLevel", result.getRiskLevel() != null ? result.getRiskLevel().getCode() : null);
            summary.put("analysisConfidence", result.getTextResult() != null ? result.getTextResult().getConfidence() : null);
            summary.put("riskScore", result.getRiskScore());
            summary.put("attentionPoints", result.getAttentionPoints());
            summary.put("trendKeywords", result.getTrendKeywords());
            report.setEmotionSummary(objectMapper.writeValueAsString(summary));
        } catch (Exception e) {
            log.error("序列化情绪统计失败", e);
        }

        report.setTrendAnalysis(generateTrendAnalysis(emotionStats, riskStats, dominantEmotion));
        report.setAdvice(comfortGenerator.getAdvice());

        reportMapper.insert(report);

        return report;
    }

    @Override
    public EmotionStats getSessionEmotionStats(Long conversationId) {
        List<ConversationMessage> messages = messageMapper.selectByConversationId(conversationId);

        EmotionStats stats = new EmotionStats();
        stats.setTotalMessages(messages.size());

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
     * 调用 EmotionChain 进行深度分析
     */
    private EmotionContext analyzeByChain(Conversation conversation, List<ConversationMessage> messages) {
        String recentText = buildRecentText(messages, MAX_RECENT_MESSAGES, MAX_TEXT_LENGTH);

        EmotionContext chainContext = new EmotionContext();
        if (conversation != null) {
            chainContext.setUserId(conversation.getUserId());
            chainContext.setConversationId(conversation.getId());
        }
        chainContext.setTextContent(recentText);

        EmotionContext result = emotionChain.execute(chainContext);

        // 更新 comfortGenerator
        comfortGenerator.setEmotion(result.getFusedEmotion());
        comfortGenerator.setRiskLevel(result.getRiskLevel());
        comfortGenerator.generate();

        return result;
    }

    /**
     * 构建最近消息文本（从后往前取，保持顺序）
     */
    private String buildRecentText(List<ConversationMessage> messages, int maxMsg, int maxChars) {
        int start = Math.max(0, messages.size() - maxMsg);
        StringBuilder sb = new StringBuilder();
        int totalLen = 0;
        for (int i = messages.size() - 1; i >= start; i--) {
            ConversationMessage msg = messages.get(i);
            String role = msg.getRole() == 1 ? "用户" : "AI";
            String content = msg.getTextContent() != null ? msg.getTextContent() : "";
            if (!content.isEmpty() && totalLen + content.length() <= maxChars) {
                sb.insert(0, role + "：" + content + "\n");
                totalLen += content.length();
            }
        }
        return sb.toString().trim();
    }

    /**
     * 生成趋势分析文本
     */
    private String generateTrendAnalysis(Map<String, Long> emotionStats,
                                        DoubleSummaryStatistics riskStats,
                                        String dominantEmotion) {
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
}