package com.emocare.ai.service.impl;

import com.emocare.ai.dto.KnowledgeMatch;
import com.emocare.ai.entity.PsychologyKnowledge;
import com.emocare.ai.mapper.KnowledgeMapper;
import com.emocare.ai.service.EmbeddingService;
import com.emocare.ai.service.KnowledgeService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识服务实现（RAG 语义检索）
 */
@Slf4j
@Service
public class KnowledgeServiceImpl implements KnowledgeService {

    private final KnowledgeMapper knowledgeMapper;
    private final EmbeddingService embeddingService;

    @Value("${ai.deepseek.match-threshold:0.75}")
    private double matchThreshold;

    private static final int TOP_K = 5;

    public KnowledgeServiceImpl(KnowledgeMapper knowledgeMapper,
                                EmbeddingService embeddingService) {
        this.knowledgeMapper = knowledgeMapper;
        this.embeddingService = embeddingService;
    }

    @Override
    public String search(String query) {
        try {
            List<PsychologyKnowledge> results = knowledgeMapper.searchByKeyword(query);

            if (results.isEmpty()) {
                return "暂无相关知识，请尝试其他关键词。";
            }

            StringBuilder context = new StringBuilder();
            for (int i = 0; i < Math.min(3, results.size()); i++) {
                PsychologyKnowledge knowledge = results.get(i);
                context.append(String.format("【%s】\n%s\n\n",
                    knowledge.getTitle(), knowledge.getContent()));
            }

            return context.toString();
        } catch (Exception e) {
            log.error("知识检索失败", e);
            return "知识检索服务暂时不可用。";
        }
    }

    @Override
    public KnowledgeMatch semanticSearch(String query) {
        try {
            // Step 1: 生成查询的 embedding
            float[] queryEmbedding = embeddingService.generateEmbedding(query);
            if (queryEmbedding == null) {
                log.warn("生成查询 embedding 失败");
                return null;
            }

            // Step 2: PGVector 搜索
            String embeddingStr = arrayToPostgresVector(queryEmbedding);
            List<PsychologyKnowledge> candidates = knowledgeMapper.searchByVector(embeddingStr, TOP_K);

            if (candidates.isEmpty()) {
                log.debug("未找到匹配的知识: {}", query);
                return null;
            }

            // Step 3: 计算余弦相似度
            PsychologyKnowledge bestMatch = null;
            double bestSimilarity = 0;

            for (PsychologyKnowledge candidate : candidates) {
                if (candidate.getEmbedding() == null) {
                    continue;
                }
                double similarity = cosineSimilarity(queryEmbedding, candidate.getEmbedding());
                if (similarity > bestSimilarity) {
                    bestSimilarity = similarity;
                    bestMatch = candidate;
                }
            }

            if (bestMatch == null || bestSimilarity < matchThreshold) {
                log.debug("最佳匹配相似度 {} 低于阈值 {}", bestSimilarity, matchThreshold);
                return null;
            }

            log.debug("语义搜索匹配成功: query={}, match={}, similarity={}",
                query, bestMatch.getTitle(), bestSimilarity);

            return new KnowledgeMatch(bestMatch, bestSimilarity);

        } catch (Exception e) {
            log.error("语义搜索失败: {}", e.getMessage(), e);
            return null;
        }
    }

    @Override
    public List<PsychologyKnowledge> getByCategory(Integer category) {
        return knowledgeMapper.selectByCategory(category);
    }

    @Override
    public float[] generateEmbedding(String text) {
        return embeddingService.generateEmbedding(text);
    }

    /**
     * 计算余弦相似度
     */
    private double cosineSimilarity(float[] a, float[] b) {
        if (a == null || b == null || a.length != b.length) {
            return 0;
        }

        double dotProduct = 0;
        double normA = 0;
        double normB = 0;

        for (int i = 0; i < a.length; i++) {
            dotProduct += a[i] * b[i];
            normA += a[i] * a[i];
            normB += b[i] * b[i];
        }

        if (normA == 0 || normB == 0) {
            return 0;
        }

        return dotProduct / (Math.sqrt(normA) * Math.sqrt(normB));
    }

    /**
     * 将 float[] 转换为 PostgreSQL 向量格式
     */
    private String arrayToPostgresVector(float[] array) {
        StringBuilder sb = new StringBuilder("[");
        for (int i = 0; i < array.length; i++) {
            if (i > 0) sb.append(",");
            sb.append(array[i]);
        }
        sb.append("]");
        return sb.toString();
    }
}
