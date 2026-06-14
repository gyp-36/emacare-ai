package com.emocare.ai.strategy;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 高风险疏导策略
 */
@Component
public class SevereStrategy implements EmotionStrategy {

    @Override
    public RiskLevel getLevel() {
        return RiskLevel.HIGH;
    }

    @Override
    public String process(EmotionResult emotion, double riskScore) {
        return String.format("我非常关注您目前的情绪状态。%s\n\n" +
                "您目前体验到的%s情绪比较强烈，这可能需要及时的关注和处理。\n\n" +
                "请您尝试以下方法：\n" +
                "1. 找一个安全、舒适的环境\n" +
                "2. 进行深呼吸或渐进式肌肉放松\n" +
                "3. 联系信任的家人或朋友\n" +
                "4. 考虑联系心理咨询师获得专业支持\n\n" +
                "您的感受很重要，请照顾好自己。",
                emotion.getDescription(),
                emotion.getEmotion());
    }

    @Override
    public String getTone() {
        return "关切";
    }

    @Override
    public boolean needProfessionalHelp() {
        return true;
    }
}