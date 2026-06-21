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
     * 知识库内容（知识库命中时使用）
     */
    protected String knowledgeContent;

    /**
     * 模板方法：固定算法骨架
     */
    public final void generate() {
        String template = fetchTemplate();
        String ragContext = searchRAG();
        String enhanced = enhanceWithAI(template, ragContext);
        formatOutput(enhanced);
    }

    /**
     * 获取基础模板（抽象方法）
     */
    protected abstract String fetchTemplate();

    /**
     * RAG 知识检索（抽象方法）
     */
    protected abstract String searchRAG();

    /**
     * AI 润色增强（抽象方法）
     */
    protected abstract String enhanceWithAI(String template, String ragContext);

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