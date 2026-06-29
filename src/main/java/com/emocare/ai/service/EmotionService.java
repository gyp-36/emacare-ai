package com.emocare.ai.service;

import com.emocare.ai.chain.EmotionContext;

import java.time.LocalDateTime;

/**
 * 情绪分析服务接口
 */
public interface EmotionService {

    /**
     * 分析文本情绪
     */
    EmotionContext analyzeText(Long userId, String textContent);

    /**
     * 多模态融合分析
     */
    EmotionContext fuseAnalyze(Long userId, String textContent, byte[] voiceData, byte[] faceData);

    /**
     * 对会话进行深度分析（用户+AI 的所有消息）
     *
     * @param userId 用户ID
     * @param conversationId 会话ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 分析上下文
     */
    EmotionContext analyzeConversation(Long userId, Long conversationId, LocalDateTime startTime, LocalDateTime endTime);
}
