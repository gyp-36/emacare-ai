package com.emocare.ai.adapter.core;

/**
 * 流式阶段标记
 * RAW    — 阶段 1：原始内容流（LLM token / 进度文本 / 解码中间结果）
 * EMOTION — 阶段 2：情绪结果（已结构化，进入业务字段）
 */
public enum StreamPhase {
    RAW,
    EMOTION
}