package com.emocare.ai.adapter.deepseek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.ChatClient;
import org.springframework.ai.chat.messages.UserMessage;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * DeepSeek 文本情绪分析适配器
 * 【强制】密钥通过配置注入，禁止硬编码
 */
@Slf4j
@Component
public class DeepSeekAdapter implements EmotionAnalyzer {

    private final ChatClient chatClient;

    @Value("${ai.deepseek.model:deepseek-chat}")
    private String model;

    public DeepSeekAdapter(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    @Override
    public EmotionResult analyze(String text) {
        String prompt = """
            你是一个专业的情绪分析助手。请分析以下文本的情绪状态。
            只返回一个 JSON 对象，格式如下：
            {"emotion": "情绪类型", "confidence": 0.85, "description": "描述"}

            情绪类型包括：happy（开心）、sad（悲伤）、anxious（焦虑）、
            angry（愤怒）、fear（恐惧）、surprise（惊讶）、neutral（中性）

            分析文本：%s
            """.formatted(text);

        try {
            String response = chatClient.call(new UserMessage(prompt));
            return parseEmotionResult(response);
        } catch (Exception e) {
            log.error("DeepSeek 情绪分析失败", e);
            return new EmotionResult("neutral", 0.5, "分析失败，返回默认结果");
        }
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        throw new UnsupportedOperationException("语音检测请使用 IFlytekAdapter");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    private EmotionResult parseEmotionResult(String response) {
        try {
            String emotion = extractJsonValue(response, "emotion");
            double confidence = Double.parseDouble(extractJsonValue(response, "confidence"));
            String description = extractJsonValue(response, "description");
            return new EmotionResult(emotion, confidence, description);
        } catch (Exception e) {
            log.error("解析 DeepSeek 响应失败", e);
            return new EmotionResult("neutral", 0.5, "解析失败，返回默认结果");
        }
    }

    private String extractJsonValue(String json, String key) {
        int start = json.indexOf("\"" + key + "\"") + key.length() + 3;
        int end = json.indexOf("\"", start);
        if (end < 0) end = json.length();
        return json.substring(start, end).trim();
    }
}