package com.emocare.ai.service;

import com.emocare.ai.chain.EmotionContext;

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
}
