package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.enums.RiskLevel;
import org.springframework.stereotype.Component;

/**
 * 情绪分析责任链组装器
 */
@Component
public class EmotionChain {

    private final TextHandler textHandler;
    private final VoiceHandler voiceHandler;
    private final FaceHandler faceHandler;
    private final RiskLevelHandler riskLevelHandler;

    public EmotionChain(TextHandler textHandler,
                        VoiceHandler voiceHandler,
                        FaceHandler faceHandler,
                        RiskLevelHandler riskLevelHandler) {
        this.textHandler = textHandler;
        this.voiceHandler = voiceHandler;
        this.faceHandler = faceHandler;
        this.riskLevelHandler = riskLevelHandler;
    }

    /**
     * 组装责任链
     */
    public EmotionHandler build() {
        textHandler.setNext(voiceHandler).setNext(faceHandler).setNext(riskLevelHandler);
        return textHandler;
    }

    /**
     * 执行责任链（同步）
     */
    public EmotionContext execute(EmotionContext context) {
        EmotionHandler chain = build();
        chain.handle(context);

        context.fuseResults();

        double riskScore = context.getRiskScore();
        context.setRiskLevel(determineRiskLevel(riskScore));

        return context;
    }

    /**
     * 流式执行责任链
     */
    public void streamExecute(EmotionContext context, StreamingCallback callback) {
        EmotionHandler chain = build();
        chain.streamAnalyze(context, callback);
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