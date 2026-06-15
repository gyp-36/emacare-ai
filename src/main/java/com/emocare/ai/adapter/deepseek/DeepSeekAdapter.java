package com.emocare.ai.adapter.deepseek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * DeepSeek 文本情绪分析适配器
 * 【强制】密钥通过配置注入，禁止硬编码
 * TODO: 后续集成 Spring AI 或直接调用 HTTP API
 */
@Slf4j
@Component
public class DeepSeekAdapter implements EmotionAnalyzer {

    @Value("${ai.deepseek.api-key:}")
    private String apiKey;

    @Value("${ai.deepseek.model:deepseek-chat}")
    private String model;

    @Value("${spring.ai.openai.base-url:https://api.deepseek.com}")
    private String baseUrl;

    @Override
    public EmotionResult analyze(String text) {
        // TODO: 实现 DeepSeek API 调用
        // 暂时返回模拟结果
        log.info("DeepSeek 情绪分析 (API Key: {}, Model: {})", apiKey != null ? "已配置" : "未配置", model);

        // 简单的关键词匹配模拟
        String emotion = "neutral";
        double confidence = 0.5;

        if (text.contains("开心") || text.contains("高兴") || text.contains("快乐")) {
            emotion = "happy";
            confidence = 0.85;
        } else if (text.contains("悲伤") || text.contains("难过") || text.contains("伤心")) {
            emotion = "sad";
            confidence = 0.80;
        } else if (text.contains("焦虑") || text.contains("紧张") || text.contains("担心")) {
            emotion = "anxious";
            confidence = 0.75;
        } else if (text.contains("愤怒") || text.contains("生气") || text.contains("气愤")) {
            emotion = "angry";
            confidence = 0.80;
        }

        return new EmotionResult(emotion, confidence, "情绪分析结果");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        throw new UnsupportedOperationException("语音检测请使用 IFlytekAdapter");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }
}