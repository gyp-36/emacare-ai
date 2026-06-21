package com.emocare.ai.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 知识库匹配结果
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class KnowledgeMatch {

    /**
     * 匹配的知识内容
     */
    private com.emocare.ai.entity.PsychologyKnowledge knowledge;

    /**
     * 相似度分数 (0.0 ~ 1.0)
     */
    private double similarity;

    /**
     * 判断是否有效匹配
     */
    public boolean isValid() {
        return knowledge != null && similarity > 0;
    }
}
