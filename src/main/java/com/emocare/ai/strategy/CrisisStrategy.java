package com.emocare.ai.strategy;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 危机干预策略
 */
@Component
public class CrisisStrategy implements EmotionStrategy {

    @Override
    public RiskLevel getLevel() {
        return RiskLevel.CRISIS;
    }

    @Override
    public String process(EmotionResult emotion, double riskScore) {
        return String.format("【重要提醒】\n\n" +
                "您的情绪状态引起了我们的高度关注。%s\n\n" +
                "如果您感到无法应对当前的情绪，请立即：\n" +
                "1. 拨打心理援助热线：400-161-9995\n" +
                "2. 联系您的紧急联系人\n" +
                "3. 前往最近的医疗机构\n\n" +
                "您不是一个人，有很多人愿意帮助您度过这个困难时期。\n" +
                "请立即寻求专业帮助。",
                emotion.getDescription());
    }

    @Override
    public String getTone() {
        return "紧急";
    }

    @Override
    public boolean needProfessionalHelp() {
        return true;
    }
}