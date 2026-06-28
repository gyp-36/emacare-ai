package com.emocare.ai.adapter.core;

/**
 * AI 情绪分析适配器接口
 * 统一接口，屏蔽不同 AI 服务商的差异
 *
 * 同步入口（保留兼容）：analyze / detect / extract
 * 流式入口（新增）：streamAnalyze — 三模态统一走这条路径
 */
public interface EmotionAnalyzer {

    /** 同步文本分析 */
    EmotionResult analyze(String text);

    /** 同步语音分析 */
    EmotionResult detect(byte[] audioData);

    /** 同步表情分析 */
    EmotionResult extract(byte[] imageData);

    /**
     * 流式分析 — 适配器按真实能力分阶段回调
     * input: String（文本路径）/ byte[]（语音路径，PCM 或 WAV）/ byte[]（表情路径，JPEG/PNG）
     * callback.onToken: 阶段 1，分片推送（LLM token 或进度文本）
     * callback.onComplete: 阶段 2，推送结构化 EmotionResult
     * callback.onError: 异常
     */
    void streamAnalyze(StreamingCallback callback, Object input);
}