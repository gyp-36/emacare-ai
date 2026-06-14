package com.emocare.ai.service;

import com.emocare.ai.entity.PsychologyKnowledge;
import com.emocare.ai.mapper.KnowledgeMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 知识服务（RAG 语义检索）
 */
@Slf4j
@Service
public class KnowledgeService {

    private final KnowledgeMapper knowledgeMapper;
    private final ChatClient chatClient;

    public KnowledgeService(KnowledgeMapper knowledgeMapper, ChatClient.Builder builder) {
        this.knowledgeMapper = knowledgeMapper;
        this.chatClient = builder.build();
    }

    /**
     * 语义检索相关知识
     */
    public String search(String query) {
        try {
            // 1. 生成查询的 embedding
            float[] queryEmbedding = generateEmbedding(query);

            // 2. 简单的关键词搜索
            List<PsychologyKnowledge> results = knowledgeMapper.searchByKeyword(query);

            if (results.isEmpty()) {
                return "暂无相关知识，请尝试其他关键词。";
            }

            // 3. 构建上下文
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

    /**
     * 根据类别获取知识
     */
    public List<PsychologyKnowledge> getByCategory(Integer category) {
        return knowledgeMapper.selectByCategory(category);
    }

    /**
     * 生成 embedding
     */
    public float[] generateEmbedding(String text) {
        // TODO: 使用 DeepSeek 或其他服务生成 embedding
        // 这里简化实现，返回随机向量
        float[] embedding = new float[1536];
        for (int i = 0; i < 1536; i++) {
            embedding[i] = (float) (Math.random() * 2 - 1);
        }
        return embedding;
    }
}