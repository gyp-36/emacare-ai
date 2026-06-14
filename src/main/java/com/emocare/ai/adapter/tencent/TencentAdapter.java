package com.emocare.ai.adapter.tencent;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 腾讯云人脸表情识别适配器
 * 【强制】密钥通过配置注入，禁止硬编码
 */
@Slf4j
@Component
public class TencentAdapter implements EmotionAnalyzer {

    @Value("${ai.tencent.secret-id:}")
    private String secretId;

    @Value("${ai.tencent.secret-key:}")
    private String secretKey;

    @Value("${ai.tencent.app-id:}")
    private String appId;

    @Override
    public EmotionResult analyze(String text) {
        throw new UnsupportedOperationException("文本分析请使用 DeepSeekAdapter");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        throw new UnsupportedOperationException("语音检测请使用 IFlytekAdapter");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        // TODO: 调用腾讯云人脸表情识别 API
        // 这里简化实现，实际需要调用腾讯云 SDK
        log.info("调用腾讯云人脸表情识别 API, appId: {}", appId);
        return new EmotionResult("happy", 0.82, "表情识别结果");
    }
}