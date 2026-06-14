package com.emocare.ai.strategy;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 低风险疏导策略
 */
@Component
public class MildStrategy implements EmotionStrategy {

    @Override
    public RiskLevel getLevel() {
        return RiskLevel.LOW;
    }

    @Override
    public String process(EmotionResult emotion, double riskScore) {
        return String.format("根据您的描述，我感受到您目前有%s的情绪体验。%s\n\n" +
                "这是一个正常范围内的情绪波动，建议您可以尝试：\n" +
                "1. 进行深呼吸放松练习\n" +
                "2. 听一些舒缓的音乐\n" +
                "3. 与朋友倾诉交流",
                emotion.getEmotion(),
                emotion.getDescription());
    }

    @Override
    public String getTone() {
        return "温和";
    }

    @Override
    public boolean needProfessionalHelp() {
        return false;
    }
}