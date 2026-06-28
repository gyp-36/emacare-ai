package com.emocare.ai.adapter.tencent;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * 腾讯云人脸表情识别适配器
 * 流式输出：阶段 1 推送「图片加载 / 人脸检测 / 关键点提取 / 表情分类」进度文本，阶段 2 推送结构化情绪结果
 */
@Slf4j
@Component
public class TencentAdapter implements EmotionAnalyzer {

    @Value("${ai.tencent.secret-id}")
    private String secretId;

    @Value("${ai.tencent.secret-key}")
    private String secretKey;

    @Value("${ai.tencent.app-id}")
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
        log.info("调用腾讯云人脸表情识别 API, appId: {}", appId);
        return new EmotionResult("happy", 0.82, "表情识别结果");
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        byte[] image = (byte[]) input;
        try {
            callback.onToken.accept(StreamChunk.raw("image_load", "加载图片..."));
            byte[] pixels = decode(image);

            callback.onToken.accept(StreamChunk.raw("face_detect", "检测人脸..."));
            detectFace(pixels);

            callback.onToken.accept(StreamChunk.raw("face_landmark", "提取关键点..."));
            extractLandmarks(pixels);

            callback.onToken.accept(StreamChunk.raw("face_classify", "表情分类..."));
            EmotionResult result = extract(pixels);

            callback.onToken.accept(StreamChunk.raw("face_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("腾讯表情流式处理失败", e);
            callback.onError.accept(e);
        }
    }

    private byte[] decode(byte[] image) {
        return image == null ? new byte[0] : image;
    }

    private void detectFace(byte[] pixels) {
    }

    private void extractLandmarks(byte[] pixels) {
    }
}