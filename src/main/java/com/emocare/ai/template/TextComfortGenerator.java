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
            return "情绪共情：\n" + knowledgeContent + "\n\n调节建议：\n" + advice;
        }

        String prompt = """
            你是一位资深心理疏导师，擅长用温暖、专业的方式帮助用户理解和调节情绪。

            用户信息：
            当前情绪：%s
            风险等级：%s（1=低风险，2=中风险，3=高风险，4=极高危机）

            请根据以上信息，生成一段完整的心理疏导内容，要求如下：

            一、情绪共情
            用温暖、理解的语言回应用户的情绪，让用户感到被接纳

            二、放松方案
            提供2-3个简单可执行的放松技巧，结合日常生活场景

            三、调节建议
            给出3条实用、可操作的情绪调节建议

            回复格式（严格按此纯文本格式，不要使用任何特殊符号如【】等）：
            情绪共情：
            （温暖、理解的语言）

            放松方案：
            1. （具体放松技巧）
            2. （具体放松技巧）

            调节建议：
            1. （实用建议）
            2. （实用建议）
            3. （实用建议）
            """.formatted(emotion, riskLevel.getDescription());

        return deepSeekAdapter.generateText(prompt);
    }

    @Override
    protected void formatOutput(String content) {
        // 解析"情绪共情："部分
        if (content.contains("情绪共情：")) {
            int start1 = content.indexOf("情绪共情：") + 5;
            int end1 = content.indexOf("放松方案：");
            if (end1 < 0) end1 = content.length();
            comfortText = content.substring(start1, end1).trim();
        }

        // 解析"放松方案："部分
        if (content.contains("放松方案：")) {
            int start2 = content.indexOf("放松方案：") + 5;
            int end2 = content.indexOf("调节建议：");
            if (end2 < 0) end2 = content.length();
            relaxationPlan = content.substring(start2, end2).trim();
        }

        // 解析"调节建议："部分
        if (content.contains("调节建议：")) {
            int start3 = content.indexOf("调节建议：") + 5;
            advice = content.substring(start3).trim();
        }
    }
}