package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import lombok.Data;

/**
 * 情绪分析上下文对象
 */
@Data
public class EmotionContext {
    private Long userId;
    private String textContent;
    private byte[] voiceData;
    private byte[] faceData;

    private EmotionResult textResult;
    private EmotionResult voiceResult;
    private EmotionResult faceResult;

    private String fusedEmotion;
    private double riskScore;
    private RiskLevel riskLevel;

    private static final double TEXT_WEIGHT = 0.4;
    private static final double VOICE_WEIGHT = 0.3;
    private static final double FACE_WEIGHT = 0.3;

    /**
     * 融合多模态分析结果
     */
    public void fuseResults() {
        StringBuilder emotions = new StringBuilder();
        double totalConfidence = 0;
        int count = 0;

        if (textResult != null) {
            emotions.append(textResult.getEmotion()).append("+");
            totalConfidence += textResult.getConfidence() * TEXT_WEIGHT;
            count++;
        }
        if (voiceResult != null) {
            emotions.append(voiceResult.getEmotion()).append("+");
            totalConfidence += voiceResult.getConfidence() * VOICE_WEIGHT;
            count++;
        }
        if (faceResult != null) {
            emotions.append(faceResult.getEmotion()).append("+");
            totalConfidence += faceResult.getConfidence() * FACE_WEIGHT;
            count++;
        }

        if (count > 0) {
            this.fusedEmotion = emotions.substring(0, emotions.length() - 1);
            this.riskScore = totalConfidence * 100;
        }
    }
}