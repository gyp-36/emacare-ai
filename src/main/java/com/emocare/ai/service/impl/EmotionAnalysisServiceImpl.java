package com.emocare.ai.service.impl;

import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.chain.EmotionChain;
import com.emocare.ai.template.TextComfortGenerator;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * 智能情绪分析服务实现
 * 直接 AI 分析模式
 */
@Slf4j
@Service
public class EmotionAnalysisServiceImpl implements EmotionAnalysisService {

    @Autowired
    private EmotionChain emotionChain;
    @Autowired
    private EmotionRecordMapper recordMapper;
    @Autowired
    private TextComfortGenerator comfortGenerator;

    @Override
    public EmotionContext analyze(Long userId, Long conversationId,
                                  String text, byte[] voice, byte[] face) {
        // 直接调用 AI 分析
        return handleAIAnalysis(userId, conversationId, text, voice, face);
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

        // 调用责任链执行分析
        EmotionContext result = emotionChain.execute(context);

        // 设置疏导内容
        comfortGenerator.setEmotion(result.getFusedEmotion());
        comfortGenerator.setRiskLevel(result.getRiskLevel());
        comfortGenerator.generate();

        // 保存情绪记录
        EmotionRecord record = buildRecord(result, userId);
        record.setInputType(determineInputType(text, voice, face));
        record.setInputContent(text);
        recordMapper.insert(record);
        result.setRecordId(record.getId());

        return result;
    }

    /**
     * 构建情绪记录
     */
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

    /**
     * 判断输入类型
     */
    private Integer determineInputType(String text, byte[] voice, byte[] face) {
        boolean hasText = text != null && !text.isEmpty();
        boolean hasVoice = voice != null && voice.length > 0;
        boolean hasFace = face != null && face.length > 0;

        if (hasVoice && hasFace) {
            return 4; // 多模态
        } else if (hasVoice) {
            return 2; // 语音
        } else if (hasFace) {
            return 3; // 表情
        } else {
            return 1; // 文本
        }
    }
}
