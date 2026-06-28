package com.emocare.ai.adapter.metrics;

import java.util.List;

/**
 * 独立的情绪指标分析接口。聊天回复走 DeepSeekAdapter.chatStream,
 * 指标走本接口,两路互不阻塞。
 *
 * 实现需在内部处理:
 *  - prompt 模板(资深心理分析师 system + 当前 user + 摘要 + 最近标签);
 *  - JSON 解析失败时返回兜底(neutral, 0.0, 1);
 *  - 调用超过 emocare.metrics.timeout-ms 时返回兜底。
 */
public interface EmotionMetricsAnalyzer {

    /**
     * 同步阻塞调用,带超时与兜底。
     *
     * @param userText         用户当前发言
     * @param rollingSummary   会话滚动摘要,可为 null
     * @param lastEmotionTags  最近 3 条情绪标签(从老到新),可为 null 或 size<3
     * @return 永不返回 null;最坏情况返回 FALLBACK 兜底结果
     */
    EmotionMetricsResult analyze(String userText, String rollingSummary, List<String> lastEmotionTags);
}