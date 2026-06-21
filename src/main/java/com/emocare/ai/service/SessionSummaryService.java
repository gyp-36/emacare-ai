package com.emocare.ai.service;

import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.Report;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 会话汇总服务接口
 */
public interface SessionSummaryService {

    /**
     * 生成会话汇总
     *
     * @param conversationId 会话ID
     * @return 生成的报告
     */
    Report generateSessionSummary(Long conversationId);

    /**
     * 生成自定义时间段的汇总
     *
     * @param userId 用户ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 生成的报告
     */
    Report generateCustomSummary(Long userId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 获取会话的情绪统计
     *
     * @param conversationId 会话ID
     * @return 情绪统计
     */
    EmotionStats getSessionEmotionStats(Long conversationId);

    /**
     * 情绪统计内部类
     */
    class EmotionStats {
        private long totalMessages;
        private long knowledgeHitCount;
        private long aiCallCount;
        private java.util.Map<String, Long> emotionDistribution;
        private String dominantEmotion;
        private double avgRiskScore;
        private double maxRiskScore;

        // Getters and Setters
        public long getTotalMessages() { return totalMessages; }
        public void setTotalMessages(long totalMessages) { this.totalMessages = totalMessages; }
        public long getKnowledgeHitCount() { return knowledgeHitCount; }
        public void setKnowledgeHitCount(long knowledgeHitCount) { this.knowledgeHitCount = knowledgeHitCount; }
        public long getAiCallCount() { return aiCallCount; }
        public void setAiCallCount(long aiCallCount) { this.aiCallCount = aiCallCount; }
        public java.util.Map<String, Long> getEmotionDistribution() { return emotionDistribution; }
        public void setEmotionDistribution(java.util.Map<String, Long> emotionDistribution) { this.emotionDistribution = emotionDistribution; }
        public String getDominantEmotion() { return dominantEmotion; }
        public void setDominantEmotion(String dominantEmotion) { this.dominantEmotion = dominantEmotion; }
        public double getAvgRiskScore() { return avgRiskScore; }
        public void setAvgRiskScore(double avgRiskScore) { this.avgRiskScore = avgRiskScore; }
        public double getMaxRiskScore() { return maxRiskScore; }
        public void setMaxRiskScore(double maxRiskScore) { this.maxRiskScore = maxRiskScore; }
    }
}
