package com.emocare.ai.service.impl;

import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.dto.KnowledgeMatch;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.PsychologyKnowledge;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.KnowledgeService;
import com.emocare.ai.chain.EmotionChain;
import com.emocare.ai.template.TextComfortGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * 智能情绪分析服务实现
 * 知识库优先 + AI 兜底的混合分析模式
 */
@Slf4j
@Service
public class EmotionAnalysisServiceImpl implements EmotionAnalysisService {

    private final KnowledgeService knowledgeService;
    private final EmotionChain emotionChain;
    private final ConversationMessageMapper messageMapper;
    private final TextComfortGenerator comfortGenerator;

    @Value("${ai.deepseek.match-threshold:0.75}")
    private double matchThreshold;

    public EmotionAnalysisServiceImpl(KnowledgeService knowledgeService,
                                     EmotionChain emotionChain,
                                     ConversationMessageMapper messageMapper,
                                     TextComfortGenerator comfortGenerator) {
        this.knowledgeService = knowledgeService;
        this.emotionChain = emotionChain;
        this.messageMapper = messageMapper;
        this.comfortGenerator = comfortGenerator;
    }

    @Override
    public EmotionContext analyze(Long userId, Long conversationId,
                                  String text, byte[] voice, byte[] face) {

        boolean hasText = text != null && !text.isEmpty();
        boolean hasVoice = voice != null && voice.length > 0;
        boolean hasFace = face != null && face.length > 0;

        // 仅文本 → 知识库优先
        if (hasText && !hasVoice && !hasFace) {
            return analyzeTextWithKnowledge(userId, conversationId, text);
        }

        // 语音或表情 → 直接 AI
        return handleAIAnalysis(userId, conversationId, text, voice, face);
    }

    /**
     * 纯文本分析：知识库优先 + AI 兜底
     */
    private EmotionContext analyzeTextWithKnowledge(Long userId,
                                                   Long conversationId, String text) {
        log.info("执行文本分析: userId={}, conversationId={}", userId, conversationId);

        // Step 1: 知识库检索
        KnowledgeMatch match = knowledgeService.semanticSearch(text);

        if (match != null && match.getSimilarity() >= matchThreshold) {
            log.info("知识库命中: title={}, similarity={}",
                match.getKnowledge().getTitle(), match.getSimilarity());
            return handleKnowledgeHit(userId, conversationId, text, match);
        }

        // Step 2: 未命中 - AI 分析
        log.info("知识库未命中，调用 AI 分析");
        return handleAIAnalysis(userId, conversationId, text, null, null);
    }

    /**
     * 知识库命中处理
     */
    private EmotionContext handleKnowledgeHit(Long userId, Long conversationId,
                                             String text, KnowledgeMatch match) {
        PsychologyKnowledge knowledge = match.getKnowledge();

        // 保存消息记录
        ConversationMessage message = new ConversationMessage();
        message.setConversationId(conversationId);
        message.setUserId(userId);
        message.setRole(0);  // 用户消息
        message.setContentType(0);  // 文本
        message.setTextContent(text);
        message.setEmotionType(mapCategoryToEmotion(knowledge.getCategory()));
        message.setEmotionConfidence(BigDecimal.valueOf(match.getSimilarity()));
        message.setRiskLevel(estimateRiskLevel(knowledge.getCategory()));
        message.setAnalysisSource("KNOWLEDGE");
        messageMapper.insert(message);

        // 设置疏导内容
        comfortGenerator.setEmotion(message.getEmotionType());
        comfortGenerator.setRiskLevel(RiskLevel.fromCode(message.getRiskLevel()));
        comfortGenerator.setKnowledgeContent(knowledge.getContent());
        comfortGenerator.generate();

        // 构建上下文
        EmotionContext context = new EmotionContext();
        context.setUserId(userId);
        context.setConversationId(conversationId);
        context.setTextContent(text);
        context.setFusedEmotion(message.getEmotionType());
        context.setRiskScore(match.getSimilarity() * 100);
        context.setRiskLevel(RiskLevel.fromCode(message.getRiskLevel()));
        context.setAnalysisSource("KNOWLEDGE");
        context.setMatchedKnowledge(knowledge);
        context.setMessageId(message.getId());

        return context;
    }

    /**
     * AI 分析处理
     */
    private EmotionContext handleAIAnalysis(Long userId, Long conversationId,
                                            String text, byte[] voice, byte[] face) {
        EmotionContext context = new EmotionContext();
        context.setUserId(userId);
        context.setConversationId(conversationId);
        context.setTextContent(text);
        context.setVoiceData(voice);
        context.setFaceData(face);

        // 调用原有责任链
        EmotionContext result = emotionChain.execute(context);
        result.setAnalysisSource("AI");

        // 更新消息记录
        if (result.getMessageId() != null) {
            ConversationMessage message = messageMapper.selectById(result.getMessageId());
            if (message != null) {
                message.setAnalysisSource("AI");
                messageMapper.updateById(message);
            }
        }

        return result;
    }

    /**
     * 将知识库类别映射为情绪类型
     */
    private String mapCategoryToEmotion(Integer category) {
        if (category == null) {
            return "neutral";
        }
        return switch (category) {
            case 1 -> "happy";
            case 2 -> "sad";
            case 3 -> "anxious";
            case 4 -> "fearful";
            case 5 -> "angry";
            default -> "neutral";
        };
    }

    /**
     * 根据知识库类别评估风险等级
     */
    private Integer estimateRiskLevel(Integer category) {
        if (category == null) {
            return 1;
        }
        return switch (category) {
            case 1 -> 1;  // 开心 - 低风险
            case 2 -> 2;  // 悲伤 - 中风险
            case 3 -> 3;  // 焦虑 - 高风险
            case 4, 5 -> 4;  // 恐惧/愤怒 - 危机
            default -> 1;
        };
    }
}
