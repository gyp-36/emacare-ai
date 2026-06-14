package com.emocare.ai.service;

import org.springframework.stereotype.Service;

/**
 * 知识服务（RAG 预留）
 */
@Service
public class KnowledgeService {

    /**
     * 语义检索相关知识
     */
    public String search(String query) {
        // TODO: 实现 RAG 语义检索
        return "当前情绪相关的心理学知识：情绪是人对客观事物的主观体验，适当的情绪表达有助于心理健康。";
    }

    /**
     * 生成 embedding
     */
    public float[] generateEmbedding(String text) {
        // TODO: 使用 DeepSeek 或其他服务生成 embedding
        return new float[1536];
    }
}