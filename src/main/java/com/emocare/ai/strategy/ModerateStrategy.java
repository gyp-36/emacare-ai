package com.emocare.ai.strategy;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 中风险疏导策略
 */
@Component
public class ModerateStrategy implements EmotionStrategy {

    @Override
    public RiskLevel getLevel() {
        return RiskLevel.MEDIUM;
    }

    @Override
    public String process(EmotionResult emotion, double riskScore) {
        return String.format("我注意到您目前有较为明显的%s情绪体验。%s\n\n" +
                "这种情绪状态持续可能会影响您的生活质量，建议您：\n" +
                "1. 尝试记录情绪日记，了解情绪触发因素\n" +
                "2. 进行规律的运动，如散步、瑜伽等\n" +
                "3. 给自己一些放松的时间\n" +
                "4. 如果情绪持续低落，建议寻求专业帮助",
                emotion.getEmotion(),
                emotion.getDescription());
    }

    @Override
    public String getTone() {
        return "关怀";
    }

    @Override
    public boolean needProfessionalHelp() {
        return false;
    }
}