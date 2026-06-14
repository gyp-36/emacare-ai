package com.emocare.ai.strategy;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;

/**
 * 情绪疏导策略接口
 */
public interface EmotionStrategy {

    /**
     * 获取策略对应的风险等级
     */
    RiskLevel getLevel();

    /**
     * 处理情绪
     */
    String process(EmotionResult emotion, double riskScore);

    /**
     * 获取疏导语气
     */
    String getTone();

    /**
     * 是否需要推荐专业咨询
     */
    boolean needProfessionalHelp();
}