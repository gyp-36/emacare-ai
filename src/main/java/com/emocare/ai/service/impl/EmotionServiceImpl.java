package com.emocare.ai.service.impl;

import com.emocare.ai.chain.EmotionChain;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.template.TextComfortGenerator;
import org.springframework.stereotype.Service;

/**
 * 情绪分析服务实现
 */
@Service
public class EmotionServiceImpl implements EmotionService {

    private final EmotionChain emotionChain;
    private final EmotionRecordMapper recordMapper;
    private final TextComfortGenerator comfortGenerator;

    public EmotionServiceImpl(EmotionChain emotionChain,
                             EmotionRecordMapper recordMapper,
                             TextComfortGenerator comfortGenerator) {
        this.emotionChain = emotionChain;
        this.recordMapper = recordMapper;
        this.comfortGenerator = comfortGenerator;
    }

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
