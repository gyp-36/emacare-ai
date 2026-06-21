package com.emocare.ai.service;

import com.emocare.ai.mapper.KnowledgeMapper;
import com.emocare.ai.entity.PsychologyKnowledge;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Embedding 服务
 * 用于生成文本向量和初始化知识库向量
 */
@Slf4j
@Service
public class EmbeddingService {

    @Autowired
    private KnowledgeMapper knowledgeMapper;

    @Value("${ai.deepseek.match-threshold:0.75}")
    private double matchThreshold;

    private static final int EMBEDDING_DIMENSION = 1536;

    /**
     * 生成文本的 embedding 向量
     * 这里需要接入 DeepSeek 或 OpenAI 的 embedding API
     * 暂时返回 null，后续需要实现实际的 API 调用
     */
    public float[] generateEmbedding(String text) {
        // TODO: 实现实际的 embedding API 调用
        // 可以使用 DeepSeek 的 embedding API 或 OpenAI 的 text-embedding-ada-002
        log.warn("Embedding API 未实现，请接入 DeepSeek/OpenAI embedding API");
        return null;
    }

    /**
     * 初始化知识库中所有缺失 embedding 的知识条目
     * 首次部署时执行一次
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
                // 组合标题和内容生成 embedding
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
