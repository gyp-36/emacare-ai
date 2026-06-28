package com.emocare.ai.service;

import com.emocare.ai.mapper.KnowledgeMapper;
import com.emocare.ai.entity.PsychologyKnowledge;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.embedding.EmbeddingModel;
import org.springframework.ai.embedding.EmbeddingResponse;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Embedding 服务（基于 Spring AI 1.1.2 EmbeddingModel）
 * 用于生成文本向量和初始化知识库向量
 */
@Slf4j
@Service
public class EmbeddingService {

    @Autowired
    private KnowledgeMapper knowledgeMapper;

    @Autowired
    private EmbeddingModel embeddingModel;

    @Value("${ai.deepseek.match-threshold:0.75}")
    private double matchThreshold;

    private static final int EMBEDDING_DIMENSION = 1536;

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
     * 批量生成 embedding（用于知识库初始化）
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

    /**
     * 初始化知识库中所有缺失 embedding 的知识条目
     */
    public void initializeKnowledgeEmbeddings() {
        log.info("开始初始化知识库 embedding...");

        List<PsychologyKnowledge> knowledgeList = knowledgeMapper.selectAllWithoutEmbedding();
        log.info("需要初始化 {} 条知识", knowledgeList.size());

        if (knowledgeList.isEmpty()) {
            log.info("没有需要初始化的知识条目");
            return;
        }

        int successCount = 0;
        int failCount = 0;

        for (PsychologyKnowledge knowledge : knowledgeList) {
            try {
                String textToEmbed = knowledge.getTitle() + " " + knowledge.getContent();
                float[] embedding = generateEmbedding(textToEmbed);

                if (embedding != null && embedding.length == EMBEDDING_DIMENSION) {
                    knowledge.setEmbedding(embedding);
                    knowledgeMapper.updateById(knowledge);
                    successCount++;

                    if (successCount % 10 == 0) {
                        log.info("已初始化 {}/{} 条", successCount, knowledgeList.size());
                    }
                } else {
                    failCount++;
                    log.warn("知识 {} embedding 生成失败或维度异常", knowledge.getId());
                }
            } catch (Exception e) {
                failCount++;
                log.error("知识 {} embedding 初始化失败: {}", knowledge.getId(), e.getMessage());
            }
        }

        log.info("知识库 embedding 初始化完成: 成功={}, 失败={}", successCount, failCount);
    }

    /**
     * 检查知识库是否已初始化
     */
    public boolean isKnowledgeBaseInitialized() {
        List<PsychologyKnowledge> withoutEmbedding = knowledgeMapper.selectAllWithoutEmbedding();
        return withoutEmbedding.isEmpty();
    }

    /**
     * 获取匹配阈值
     */
    public double getMatchThreshold() {
        return matchThreshold;
    }
}