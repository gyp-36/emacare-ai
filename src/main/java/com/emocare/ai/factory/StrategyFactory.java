package com.emocare.ai.factory;

import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.strategy.CrisisStrategy;
import com.emocare.ai.strategy.EmotionStrategy;
import com.emocare.ai.strategy.MildStrategy;
import com.emocare.ai.strategy.ModerateStrategy;
import com.emocare.ai.strategy.SevereStrategy;
import org.springframework.stereotype.Component;

/**
 * 情绪疏导策略工厂
 */
@Component
public class StrategyFactory {

    private final MildStrategy mildStrategy;
    private final ModerateStrategy moderateStrategy;
    private final SevereStrategy severeStrategy;
    private final CrisisStrategy crisisStrategy;

    public StrategyFactory(MildStrategy mildStrategy,
                          ModerateStrategy moderateStrategy,
                          SevereStrategy severeStrategy,
                          CrisisStrategy crisisStrategy) {
        this.mildStrategy = mildStrategy;
        this.moderateStrategy = moderateStrategy;
        this.severeStrategy = severeStrategy;
        this.crisisStrategy = crisisStrategy;
    }

    /**
     * 根据风险等级获取策略
     */
    public EmotionStrategy getStrategy(RiskLevel level) {
        return switch (level) {
            case LOW -> mildStrategy;
            case MEDIUM -> moderateStrategy;
            case HIGH -> severeStrategy;
            case CRISIS -> crisisStrategy;
        };
    }

    /**
     * 根据风险等级代码获取策略
     */
    public EmotionStrategy getStrategy(int levelCode) {
        RiskLevel level = RiskLevel.fromCode(levelCode);
        return getStrategy(level);
    }
}