package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamPhase;
import com.emocare.ai.adapter.core.StreamingCallback;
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

    @Override
    public void streamAnalyze(EmotionContext context, StreamingCallback callback) {
        if (!shouldHandle(context)) {
            callback.onComplete.accept(null);
            return;
        }

        // 发送 risk 阶段的 chunk 事件
        StreamChunk riskChunk = new StreamChunk();
        riskChunk.setPhase(StreamPhase.EMOTION);
        riskChunk.setStage("risk_calculate");
        riskChunk.setToken("风险等级计算中...");
        callback.onToken.accept(riskChunk);

        // 执行风险等级计算
        process(context);

        // 最后一个 handler，执行融合并通知完成
        context.fuseResults();
        callback.onComplete.accept(null);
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