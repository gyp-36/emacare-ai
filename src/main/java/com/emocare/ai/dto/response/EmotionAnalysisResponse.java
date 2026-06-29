package com.emocare.ai.dto.response;

import com.emocare.ai.enums.RiskLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 情绪分析响应
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class EmotionAnalysisResponse {

    /**
     * 情绪记录ID
     */
    private Long recordId;

    /**
     * 情绪类型
     */
    private String emotion;

    /**
     * 置信度
     */
    private double confidence;

    /**
     * 风险等级
     */
    private RiskLevel riskLevel;

    /**
     * 风险分数
     */
    private double riskScore;

    /**
     * 疏导文本
     */
    private String comfortText;

    /**
     * 放松计划
     */
    private String relaxationPlan;

    /**
     * 建议
     */
    private String advice;
}
