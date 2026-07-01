package com.emocare.ai.template;

import com.emocare.ai.enums.RiskLevel;
import lombok.Data;

/**
 * 疏导内容生成器（模板方法模式）
 */
@Data
public abstract class ComfortGenerator {

    protected RiskLevel riskLevel;
    protected String emotion;
    protected String comfortText;
    protected String relaxationPlan;
    protected String advice;

    /**
     * 模板方法：固定算法骨架
     */
    public final void generate() {
        String template = fetchTemplate();
        String enhanced = enhanceWithAI(template);
        formatOutput(enhanced);
    }

    /**
     * 获取基础模板（抽象方法）
     */
    protected abstract String fetchTemplate();

    /**
     * AI 润色增强（抽象方法）
     */
    protected abstract String enhanceWithAI(String template);

    /**
     * 格式化输出（抽象方法）
     */
    protected abstract void formatOutput(String content);

    public String getComfortText() {
        return comfortText;
    }

    public String getRelaxationPlan() {
        return relaxationPlan;
    }

    public String getAdvice() {
        return advice;
    }
}
