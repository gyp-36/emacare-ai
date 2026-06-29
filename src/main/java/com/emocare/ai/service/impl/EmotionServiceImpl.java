package com.emocare.ai.service.impl;

import com.emocare.ai.chain.EmotionChain;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.template.TextComfortGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 情绪分析服务实现
 */
@Slf4j
@Service
public class EmotionServiceImpl implements EmotionService {

    @Autowired
    private EmotionChain emotionChain;
    @Autowired
    private EmotionRecordMapper recordMapper;
    @Autowired
    private ConversationMessageMapper messageMapper;
    @Autowired
    private TextComfortGenerator comfortGenerator;

    @Override
    public EmotionContext analyzeText(Long userId, String textContent) {
        EmotionContext context = new EmotionContext();
        context.setUserId(userId);
        context.setTextContent(textContent);

        EmotionContext result = emotionChain.execute(context);

        comfortGenerator.setEmotion(result.getFusedEmotion());
        comfortGenerator.setRiskLevel(result.getRiskLevel());
        comfortGenerator.generate();

        EmotionRecord record = buildRecord(result, userId);
        record.setInputType(1);
        record.setInputContent(textContent);
        recordMapper.insert(record);

        return result;
    }

    @Override
    public EmotionContext fuseAnalyze(Long userId, String textContent,
                                      byte[] voiceData, byte[] faceData) {
        EmotionContext context = new EmotionContext();
        context.setUserId(userId);
        context.setTextContent(textContent);
        context.setVoiceData(voiceData);
        context.setFaceData(faceData);

        EmotionContext result = emotionChain.execute(context);

        comfortGenerator.setEmotion(result.getFusedEmotion());
        comfortGenerator.setRiskLevel(result.getRiskLevel());
        comfortGenerator.generate();

        EmotionRecord record = buildRecord(result, userId);
        recordMapper.insert(record);

        return result;
    }

    @Override
    public EmotionContext analyzeConversation(Long userId, Long conversationId,
                                              LocalDateTime startTime, LocalDateTime endTime) {
        // 1. 查询指定时间范围内的所有消息
        List<ConversationMessage> messages;
        if (startTime != null && endTime != null) {
            messages = messageMapper.selectByUserIdAndConversationIdAndTimeRange(
                userId, conversationId, startTime, endTime);
        } else {
            messages = messageMapper.selectByConversationId(conversationId);
        }

        if (messages == null || messages.isEmpty()) {
            log.warn("会话 {} 在指定时间范围内没有消息", conversationId);
            return null;
        }

        // 2. 拼接用户消息和AI回复为分析文本
        StringBuilder analysisText = new StringBuilder();
        for (ConversationMessage msg : messages) {
            String role = msg.getRole() == 1 ? "用户" : "AI";
            String content = msg.getTextContent() != null ? msg.getTextContent() : "";
            if (!content.isEmpty()) {
                analysisText.append(role).append("：").append(content).append("\n");
            }
        }

        String fullText = analysisText.toString();
        if (fullText.isEmpty()) {
            log.warn("会话 {} 没有可分析的文本内容", conversationId);
            return null;
        }

        // 3. 调用 EmotionChain 进行分析
        EmotionContext context = new EmotionContext();
        context.setUserId(userId);
        context.setConversationId(conversationId);
        context.setTextContent(fullText);

        EmotionContext result = emotionChain.execute(context);

        // 4. 统计情绪分布
        Map<String, Long> emotionDistribution = messages.stream()
            .filter(m -> m.getEmotionType() != null && !m.getEmotionType().isEmpty())
            .collect(Collectors.groupingBy(ConversationMessage::getEmotionType, Collectors.counting()));
        result.setAttentionPoints(emotionDistribution.keySet().stream().collect(Collectors.toList()));

        // 5. 计算情绪稳定度（基于风险等级标准差）
        double[] riskLevels = messages.stream()
            .filter(m -> m.getRiskLevel() != null)
            .mapToDouble(m -> m.getRiskLevel().doubleValue())
            .toArray();
        if (riskLevels.length > 0) {
            double avg = 0;
            for (double r : riskLevels) avg += r;
            avg /= riskLevels.length;
            double variance = 0;
            for (double r : riskLevels) variance += (r - avg) * (r - avg);
            variance /= riskLevels.length;
            double stdDev = Math.sqrt(variance);
            // 稳定度 = 1 / (1 + 标准差)，值越高越稳定
            double stability = 1.0 / (1.0 + stdDev);
            result.setTrendKeywords(List.of(String.format("情绪稳定度: %.2f", stability)));
        }

        // 6. 生成舒适文本
        comfortGenerator.setEmotion(result.getFusedEmotion());
        comfortGenerator.setRiskLevel(result.getRiskLevel());
        comfortGenerator.generate();

        // 7. 保存情绪记录
        EmotionRecord record = buildRecord(result, userId);
        record.setInputType(1);
        record.setInputContent(fullText);
        recordMapper.insert(record);
        result.setRecordId(record.getId());

        return result;
    }

    private EmotionRecord buildRecord(EmotionContext context, Long userId) {
        EmotionRecord record = new EmotionRecord();
        record.setUserId(userId);
        if (context.getTextResult() != null) {
            record.setTextEmotion(context.getTextResult().getEmotion());
            record.setTextConfidence(context.getTextResult().getConfidence());
        }
        if (context.getVoiceResult() != null) {
            record.setVoiceEmotion(context.getVoiceResult().getEmotion());
            record.setVoiceConfidence(context.getVoiceResult().getConfidence());
        }
        if (context.getFaceResult() != null) {
            record.setFaceEmotion(context.getFaceResult().getEmotion());
            record.setFaceConfidence(context.getFaceResult().getConfidence());
        }
        record.setFusedEmotion(context.getFusedEmotion());
        record.setRiskLevel(context.getRiskLevel().getCode());
        record.setRiskScore(context.getRiskScore());
        return record;
    }
}