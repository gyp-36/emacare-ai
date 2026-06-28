package com.emocare.ai.adapter.core;

/**
 * 流式分析回调 — 三阶段：原始 token、情绪结果、异常
 * 由调用方（Service 层）实现，注入到适配器的 streamAnalyze 中
 */
public class StreamingCallback {

    public final java.util.function.Consumer<StreamChunk> onToken;
    public final java.util.function.Consumer<EmotionResult> onComplete;
    public final java.util.function.Consumer<Throwable> onError;

    public StreamingCallback(java.util.function.Consumer<StreamChunk> onToken,
                              java.util.function.Consumer<EmotionResult> onComplete,
                              java.util.function.Consumer<Throwable> onError) {
        this.onToken = onToken;
        this.onComplete = onComplete;
        this.onError = onError;
    }

    public static StreamingCallback noop() {
        return new StreamingCallback(c -> {}, r -> {}, e -> {});
    }
}