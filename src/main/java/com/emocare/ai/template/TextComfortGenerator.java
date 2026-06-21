package com.emocare.ai.template;

import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.mapper.ComfortTemplateMapper;
import com.emocare.ai.service.KnowledgeService;
import org.springframework.stereotype.Component;

/**
 * 文本疏导内容生成器
 */
@Component
public class TextComfortGenerator extends ComfortGenerator {

    private final ComfortTemplateMapper templateMapper;
    private final KnowledgeService knowledgeService;
    private final DeepSeekAdapter deepSeekAdapter;

    public TextComfortGenerator(ComfortTemplateMapper templateMapper,
                                KnowledgeService knowledgeService,
                                DeepSeekAdapter deepSeekAdapter) {
        this.templateMapper = templateMapper;
        this.knowledgeService = knowledgeService;
        this.deepSeekAdapter = deepSeekAdapter;
    }

    @Override
    protected String fetchTemplate() {
        var template = templateMapper.selectTemplate(
            1, emotion, riskLevel.getCode());
        return template != null ? template.getContent() : "您好，我理解您目前的情绪";
    }

    @Override
    protected String searchRAG() {
        String query = String.format("%s %s", emotion, riskLevel.getDescription());
        return knowledgeService.search(query);
    }

    @Override
    protected String enhanceWithAI(String template, String ragContext) {
        // 如果知识库已命中，直接使用知识库内容
        if (knowledgeContent != null && !knowledgeContent.isEmpty()) {
            return """
                【疏导文案】
                %s

                【调节建议】
                %s
                """.formatted(knowledgeContent, advice);
        }

        String prompt = """
            你是一个专业的心理疏导师。请根据以下信息生成一段疏导内容：

            用户情绪：%s
            风险等级：%s

            基础模板：
            %s

            相关知识：
            %s

            请生成一段温暖、专业的疏导内容，包含：
            1. 对用户情绪的共情理解
            2. 具体的放松方案建议
            3. 实用的情绪调节建议

            回复格式：
            【疏导文案】
            ...
            【放松方案】
            ...
            【调节建议】
            ...
            """.formatted(emotion, riskLevel.getDescription(), template, ragContext);

        return deepSeekAdapter.analyze(prompt).getDescription();
    }

    @Override
    protected void formatOutput(String content) {
        if (content.contains("【疏导文案】")) {
            int start1 = content.indexOf("【疏导文案】") + 6;
            int end1 = content.indexOf("【放松方案】");
            comfortText = content.substring(start1, end1).trim();
        }

        if (content.contains("【放松方案】")) {
            int start2 = content.indexOf("【放松方案】") + 6;
            int end2 = content.indexOf("【调节建议】");
            if (end2 < 0) end2 = content.length();
            relaxationPlan = content.substring(start2, end2).trim();
        }

        if (content.contains("【调节建议】")) {
            int start3 = content.indexOf("【调节建议】") + 6;
            advice = content.substring(start3).trim();
        }
    }
}