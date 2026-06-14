package com.emocare.ai.chain;

import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 风险等级判定处理器
 */
@Component
public class RiskLevelHandler extends EmotionHandler {

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getRiskScore() > 0;
    }

    @Override
    protected void process(EmotionContext context) {
        double riskScore = context.getRiskScore();
        RiskLevel level = determineRiskLevel(riskScore);
        context.setRiskLevel(level);
    }

    private RiskLevel determineRiskLevel(double riskScore) {
        if (riskScore >= 90) {
            return RiskLevel.CRISIS;
        } else if (riskScore >= 70) {
            return RiskLevel.HIGH;
        } else if (riskScore >= 40) {
            return RiskLevel.MEDIUM;
        } else {
            return RiskLevel.LOW;
        }
    }
}