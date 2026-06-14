package com.emocare.ai.adapter.iflytek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 讯飞语音情感识别适配器
 * 【强制】密钥通过配置注入，禁止硬编码
 */
@Slf4j
@Component
public class IFlytekAdapter implements EmotionAnalyzer {

    @Value("${ai.iflytek.app-id:}")
    private String appId;

    @Value("${ai.iflytek.api-key:}")
    private String apiKey;

    @Value("${ai.iflytek.api-secret:}")
    private String apiSecret;

    @Override
    public EmotionResult analyze(String text) {
        throw new UnsupportedOperationException("文本分析请使用 DeepSeekAdapter");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        // TODO: 调用讯飞语音情感识别 API
        // 这里简化实现，实际需要调用讯飞 SDK
        log.info("调用讯飞语音情感识别 API, appId: {}", appId);
        return new EmotionResult("anxious", 0.78, "语音情感检测结果");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }
}