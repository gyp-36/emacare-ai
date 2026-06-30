package com.emocare.ai.adapter.core;

import lombok.*;

/**
 * 情绪分析结果
 */
@Data
public class EmotionResult {
    private String emotion;
    private double confidence;
    private String description;
    private String transcription;  // ASR 转写文本

    public EmotionResult(String emotion, double confidence, String description) {
        this.emotion = emotion;
        this.confidence = confidence;
        this.description = description;
        this.transcription = null;
    }

    public EmotionResult(String emotion, double confidence, String description, String transcription) {
        this.emotion = emotion;
        this.confidence = confidence;
        this.description = description;
        this.transcription = transcription;
    }
}