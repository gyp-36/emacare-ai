package com.emocare.ai.adapter.metrics;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * LLM 输出的结构化情绪指标。emotion/confidence/riskLevel 由模型直出,
 * attentionPoints/trendKeywords 用于聊天模型上下文与前端 UI 展示。
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionMetricsResult {

    private String emotion;

    private Double confidence;

    private Integer riskLevel;

    private List<String> attentionPoints;

    private List<String> trendKeywords;

    /** "AI" / "FALLBACK" — 用于 SSE emotion 事件的 analysisSource 字段 */
    @Builder.Default
    private String source = "AI";
}