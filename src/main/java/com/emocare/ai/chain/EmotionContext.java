package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import lombok.Data;

import java.util.List;

/**
 * 情绪分析上下文对象
 */
@Data
public class EmotionContext {
    private Long userId;
    private Long conversationId;

    private String textContent;
    private byte[] voiceData;
    private byte[] faceData;

    private EmotionResult textResult;
    private EmotionResult voiceResult;
    private EmotionResult faceResult;

    /**
     * ASR 语音转写文本
     */
    private String voiceText;

    private String fusedEmotion;
    private double riskScore;
    private RiskLevel riskLevel;

    /**
     * 分析来源：AI=AI分析
     */
    private String analysisSource;

    /**
     * 关联的消息ID
     */
    private Long messageId;

    /**
     * 关联的情绪记录ID
     */
    private Long recordId;

    /**
     * 注意力关键词列表
     */
    private List<String> attentionPoints;

    /**
     * 趋势关键词列表
     */
    private List<String> trendKeywords;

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