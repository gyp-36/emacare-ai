package com.emocare.ai.adapter.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 情绪分析结果
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class EmotionResult {
    private String emotion;
    private double confidence;
    private String description;
}