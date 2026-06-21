package com.emocare.ai.dto.vo;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 融合分析结果 VO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class FuseAnalysisVO {
    private String fusedEmotion;
    private RiskLevel riskLevel;
    private Double riskScore;
    private String comfortText;
    private String relaxationPlan;
    private String advice;
}
