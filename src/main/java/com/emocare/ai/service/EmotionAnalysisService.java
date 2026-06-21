package com.emocare.ai.service;

import com.emocare.ai.chain.EmotionContext;

/**
 * 智能情绪分析服务接口
 * 知识库优先 + AI 兜底的混合分析模式
 */
public interface EmotionAnalysisService {

    /**
     * 智能混合分析
     * 规则：
     * - 纯文本：知识库优先，AI 兜底
     * - 语音或表情：直接 AI 分析
     *
     * @param userId 用户ID
     * @param conversationId 会话ID（可选）
     * @param text 文本内容
     * @param voice 语音数据
     * @param face 表情数据
     * @return 分析上下文
     */
    EmotionContext analyze(Long userId, Long conversationId, String text, byte[] voice, byte[] face);
}
