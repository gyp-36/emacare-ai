package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;
import java.util.Map;

/**
 * 会话深度分析结果 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ConversationAnalysisVO {

    private Long conversationId;

    private String fusedEmotion;

    private RiskLevel riskLevel;

    private double riskScore;

    private String dominantEmotion;

    private Map<String, Long> emotionDistribution;

    private List<String> attentionPoints;

    private List<String> trendKeywords;

    private String comfortText;

    private String relaxationPlan;

    private String advice;

    private int totalMessages;

    private Double emotionStability;
}