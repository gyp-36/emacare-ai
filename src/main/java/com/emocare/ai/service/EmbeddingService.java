package com.emocare.ai.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Embedding 服务（基于 Spring AI 1.1.2 EmbeddingModel）
 * 用于生成文本向量
 */
@Slf4j
@Service
public class EmbeddingService {

    @Autowired
    private EmbeddingModel embeddingModel;

    /**
     * 生成文本的 embedding 向量
     */
    public float[] generateEmbedding(String text) {
        if (text == null || text.isBlank()) {
            return null;
        }
        try {
            return embeddingModel.embed(text);
        } catch (Exception e) {
            log.error("Embedding 生成失败：{}", e.getMessage(), e);
            return null;
        }
    }

    /**
     * 批量生成 embedding
     */
    public List<float[]> generateEmbeddings(List<String> texts) {
        if (texts == null || texts.isEmpty()) {
            return List.of();
        }
        try {
            EmbeddingResponse resp = embeddingModel.embedForResponse(texts);
            return resp.getResults().stream()
                    .map(r -> r.getOutput())
                    .toList();
        } catch (Exception e) {
            log.error("批量 Embedding 生成失败：{}", e.getMessage(), e);
            return List.of();
        }
    }
}
