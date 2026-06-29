package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.metrics.EmotionMetricsAnalyzer;
import com.emocare.ai.adapter.metrics.EmotionMetricsResult;
import org.springframework.stereotype.Component;

import java.util.Collections;

/**
 * 文本情绪处理器
 */
@Component
public class TextHandler extends EmotionHandler {

    private final DeepSeekAdapter deepSeekAdapter;
    private final EmotionMetricsAnalyzer metricsAnalyzer;

    public TextHandler(DeepSeekAdapter deepSeekAdapter,
                       EmotionMetricsAnalyzer metricsAnalyzer) {
        this.deepSeekAdapter = deepSeekAdapter;
        this.metricsAnalyzer = metricsAnalyzer;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getTextContent() != null && !context.getTextContent().isEmpty();
    }

    @Override
    protected void process(EmotionContext context) {
        String text = context.getTextContent();
        context.setTextResult(deepSeekAdapter.analyze(text));

        // 获取完整指标（attentionPoints, trendKeywords）
        EmotionMetricsResult metrics = metricsAnalyzer.analyze(text, null, null);
        if (metrics != null) {
            context.setAttentionPoints(metrics.getAttentionPoints() != null ?
                metrics.getAttentionPoints() : Collections.emptyList());
            context.setTrendKeywords(metrics.getTrendKeywords() != null ?
                metrics.getTrendKeywords() : Collections.emptyList());
        }
    }

    @Override
    public void streamAnalyze(EmotionContext context, StreamingCallback callback) {
        if (!shouldHandle(context)) {
            continueToNext(context, callback);
            return;
        }

        String text = context.getTextContent();

        StreamingCallback textCallback = new StreamingCallback(
            chunk -> callback.onToken.accept(chunk),
            result -> {
                context.setTextResult(result);

                // 获取完整指标
                EmotionMetricsResult metrics = metricsAnalyzer.analyze(text, null, null);
                if (metrics != null) {
                    context.setAttentionPoints(metrics.getAttentionPoints() != null ?
                        metrics.getAttentionPoints() : Collections.emptyList());
                    context.setTrendKeywords(metrics.getTrendKeywords() != null ?
                        metrics.getTrendKeywords() : Collections.emptyList());
                }

                continueToNext(context, callback);
            },
            error -> callback.onError.accept(error)
        );

        deepSeekAdapter.streamAnalyze(textCallback, text);
    }
}