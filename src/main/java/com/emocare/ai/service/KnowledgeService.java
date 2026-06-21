package com.emocare.ai.service;

import com.emocare.ai.dto.KnowledgeMatch;
import com.emocare.ai.entity.PsychologyKnowledge;

import java.util.List;

/**
 * 知识服务接口（RAG 语义检索）
 */
public interface KnowledgeService {

    /**
     * 关键词检索知识
     */
    String search(String query);

    /**
     * 语义检索相关知识（基于向量相似度）
     * @param query 查询文本
     * @return 匹配结果，null 表示未匹配到
     */
    KnowledgeMatch semanticSearch(String query);

    /**
     * 根据类别获取知识
     */
    List<PsychologyKnowledge> getByCategory(Integer category);

    /**
     * 生成文本的 embedding 向量
     */
    float[] generateEmbedding(String text);
}
