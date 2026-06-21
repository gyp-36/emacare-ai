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
     * 分析来源：KNOWLEDGE=知识库, AI=AI分析
     */
    private String analysisSource;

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

    /**
     * 知识库标题（知识库命中时有值）
     */
    private String knowledgeTitle;

    /**
     * 知识库内容（知识库命中时有值）
     */
    private String knowledgeContent;
}
