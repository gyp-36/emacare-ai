package com.emocare.ai.prompt;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Component;

import java.util.Map;

/**
 * 笔记情感分析提示词提供者
 */
@Component
public class NotePromptProvider {

    @Autowired
    private PromptTemplateProvider templateProvider;

    /**
     * 构建笔记情感分析的完整提示词
     */
    public String buildAnalysisPrompt(String noteContent) {
        return templateProvider.render("note-emotion-analysis", Map.of("content", noteContent));
    }
}
