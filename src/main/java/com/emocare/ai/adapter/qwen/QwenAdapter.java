package com.emocare.ai.adapter.qwen;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamPhase;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * Qwen 语音情感识别适配器
 *
 * <p>使用阿里云百炼 DashScope qwen3-omni-flash 模型，接口：
 * <a href="https://dashscope.aliyuncs.com/api/v1/voice/a2t">官方文档</a></p>
 *
 * 鉴权方式：Bearer Token（复用 ai.dashscope.api-key）
 * 音频格式：RAW PCM 16kHz/16bit/1ch（与原 iFlytek 相同）
 */
@Slf4j
@Component
public class QwenAdapter implements EmotionAnalyzer {

    private static final String ENDPOINT = "https://dashscope.aliyuncs.com/api/v1/voice/a2t";

    private final WebClient webClient;
    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QwenAdapter(@Qualifier("aiWebClient") WebClient webClient,
                       @Value("${ai.dashscope.api-key}") String apiKey,
                       @Value("${ai.dashscope.voice-model}") String model) {
        this.webClient = webClient;
        this.apiKey = apiKey;
        this.model = model;
    }

    @Override
    public EmotionResult analyze(String text) {
        throw new UnsupportedOperationException("文本分析请使用 DeepSeekAdapter");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        if (audioData == null || audioData.length == 0) {
            return new EmotionResult("平静", 0.3, "音频为空");
        }
        return callVoiceEmotion(audioData);
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        byte[] audio = (input instanceof byte[]) ? (byte[]) input : new byte[0];
        log.info("[Qwen] streamAnalyze start, audioBytes={}", audio.length);

        callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "audio_decode", "正在解码音频..."));
        callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "audio_denoise", "正在降噪处理..."));
        callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "audio_segment", "正在语音分段..."));
        callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "voice_detect", "正在检测情感..."));

        try {
            long started = System.currentTimeMillis();
            EmotionResult result = callVoiceEmotion(audio);
            log.info("[Qwen] ← ok latencyMs={} emotion={}", System.currentTimeMillis() - started, result.getEmotion());

            callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "voice_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("[Qwen] emotion detect failed", e);
            callback.onError.accept(e);
        }
    }

    private EmotionResult callVoiceEmotion(byte[] audio) {
        Map<String, Object> body = new HashMap<>();
        body.put("model", model);

        Map<String, Object> input = new HashMap<>();
        input.put("audio", Base64.getEncoder().encodeToString(audio));
        body.put("input", input);

        Map<String, Object> parameters = new HashMap<>();
        parameters.put("sample_rate", 16000);
        parameters.put("language", "zh");
        parameters.put("task", "emotion_detection");
        body.put("parameters", parameters);

        try {
            String payloadJson = objectMapper.writeValueAsString(body);

            String responseBody = webClient.post()
                    .uri(ENDPOINT)
                    .header("Authorization", "Bearer " + apiKey)
                    .header("Content-Type", "application/json")
                    .bodyValue(payloadJson)
                    .retrieve()
                    .onStatus(s -> s.isError(), r ->
                            r.bodyToMono(String.class).flatMap(b ->
                                    Mono.error(new RuntimeException("Qwen HTTP " + r.statusCode() + " body=" + b))))
                    .bodyToMono(String.class)
                    .block();

            return parseResponse(responseBody);
        } catch (Exception e) {
            throw new RuntimeException("Qwen voice emotion detect failed: " + e.getMessage(), e);
        }
    }

    private EmotionResult parseResponse(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return new EmotionResult("平静", 0.3, "响应为空");
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode output = root.path("output");
            JsonNode textNode = output.path("text");
            if (textNode.isMissingNode() || textNode.isNull()) {
                return new EmotionResult("平静", 0.3, "未返回结果");
            }
            String rawText = textNode.asText("");
            return parseTextResult(rawText);
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            log.warn("[Qwen] parseResponse failed: {}", responseBody, e);
            throw new RuntimeException("Qwen response parse failed: " + e.getMessage(), e);
        }
    }

    /**
     * 解析 Qwen 返回的 text 字段，映射到情绪分类
     */
    private EmotionResult parseTextResult(String rawText) {
        if (rawText.isBlank()) {
            return new EmotionResult("平静", 0.3, "未返回结果");
        }
        try {
            JsonNode node = objectMapper.readTree(rawText);
            String emotion = node.path("emotion").asText("");
            double confidence = node.path("confidence").asDouble(0.5);
            if (!emotion.isEmpty()) {
                return new EmotionResult(emotion, confidence, rawText);
            }
        } catch (Exception ignore) {
        }
        String lower = rawText.toLowerCase();
        if (lower.contains("happy") || lower.contains("开心") || lower.contains("高兴") || lower.contains("愉悦")) {
            return new EmotionResult("开心", 0.7, rawText);
        }
        if (lower.contains("sad") || lower.contains("悲伤") || lower.contains("难过")) {
            return new EmotionResult("悲伤", 0.7, rawText);
        }
        if (lower.contains("angry") || lower.contains("愤怒") || lower.contains("生气")) {
            return new EmotionResult("愤怒", 0.7, rawText);
        }
        if (lower.contains("anxious") || lower.contains("焦虑") || lower.contains("不安")) {
            return new EmotionResult("焦虑", 0.7, rawText);
        }
        if (lower.contains("fear") || lower.contains("恐惧") || lower.contains("害怕")) {
            return new EmotionResult("恐惧", 0.7, rawText);
        }
        if (lower.contains("surprise") || lower.contains("惊讶") || lower.contains("吃惊")) {
            return new EmotionResult("惊讶", 0.7, rawText);
        }
        if (lower.contains("disgust") || lower.contains("厌恶") || lower.contains("反感")) {
            return new EmotionResult("厌恶", 0.7, rawText);
        }
        if (lower.contains("calm") || lower.contains("平静") || lower.contains("淡定")) {
            return new EmotionResult("平静", 0.7, rawText);
        }
        return new EmotionResult("平静", 0.5, rawText);
    }
}