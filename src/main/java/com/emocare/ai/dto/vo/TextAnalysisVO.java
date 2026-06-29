package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 文本分析结果 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class TextAnalysisVO {
    private String fusedEmotion;
    private RiskLevel riskLevel;
    private Double riskScore;
    private List<String> attentionPoints;
    private List<String> trendKeywords;
    private String comfortText;
    private String relaxationPlan;
    private String advice;
}
