package com.emocare.ai.adapter.core;

/**
 * AI 情绪分析适配器接口
 * 统一接口，屏蔽不同 AI 服务商的差异
 */
public interface EmotionAnalyzer {

    /**
     * 文本情绪分析
     */
    EmotionResult analyze(String text);

    /**
     * 语音情感检测
     */
    EmotionResult detect(byte[] audioData);

    /**
     * 表情特征提取
     */
    EmotionResult extract(byte[] imageData);
}