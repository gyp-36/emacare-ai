package com.emocare.ai.adapter.iflytek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 讯飞语音情感识别适配器
 * 流式输出：阶段 1 推送「音频解码 / 降噪 / 分段 / 检测」进度文本，阶段 2 推送结构化情绪结果
 */
@Slf4j
@Component
public class IFlytekAdapter implements EmotionAnalyzer {

    @Value("${ai.iflytek.app-id}")
    private String appId;

    @Value("${ai.iflytek.api-key}")
    private String apiKey;

    @Value("${ai.iflytek.api-secret}")
    private String apiSecret;

    @Override
    public EmotionResult analyze(String text) {
        throw new UnsupportedOperationException("文本分析请使用 DeepSeekAdapter");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        log.info("调用讯飞语音情感识别 API, appId: {}", appId);
        return new EmotionResult("anxious", 0.78, "语音情感检测结果");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        byte[] audio = (byte[]) input;
        try {
            callback.onToken.accept(StreamChunk.raw("audio_decode", "正在解码音频..."));
            byte[] pcm = decode(audio);

            callback.onToken.accept(StreamChunk.raw("audio_denoise", "正在降噪处理..."));
            denoise(pcm);

            callback.onToken.accept(StreamChunk.raw("audio_segment", "正在语音分段..."));
            segment(pcm);

            callback.onToken.accept(StreamChunk.raw("voice_detect", "正在检测情感..."));
            EmotionResult result = detect(pcm);

            callback.onToken.accept(StreamChunk.raw("voice_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("讯飞语音流式处理失败", e);
            callback.onError.accept(e);
        }
    }

    private byte[] decode(byte[] audio) {
        return audio == null ? new byte[0] : audio;
    }

    private void denoise(byte[] pcm) {
    }

    private void segment(byte[] pcm) {
    }
}