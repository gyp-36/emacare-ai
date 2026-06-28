package com.emocare.ai.adapter.iflytek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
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
 * 讯飞语音情感识别适配器（真实调用）
 *
 * <p><b>注意</b>：当前 endpoint 是<b>默认假设</b>（api-dx.xf-yun.com/v1/private/dts_se），
 * 实际接口需以讯飞控制台开通的产品文档为准。第一轮调用若 404，按真实 endpoint/path
 * 修改 {@link #ENDPOINT} 与 {@link #PATH} 即可。</p>
 *
 * 流式输出：
 *   阶段1（RAW）：audio_decode → audio_denoise → audio_segment → voice_detect 进度文本
 *   阶段2（EMOTION）：voice_result + EmotionResult
 */
@Slf4j
@Component
public class IFlytekAdapter implements EmotionAnalyzer {

    private static final String ENDPOINT = "https://api-dx.xf-yun.com";
    private static final String PATH = "/v1/private/dts_se";
    private static final String HOST = "api-dx.xf-yun.com";

    private final IFlytekAuth auth;
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.iflytek.app-id}")
    private String appId;

    public IFlytekAdapter(@Qualifier("aiWebClient") WebClient webClient,
                          @Value("${ai.iflytek.api-key}") String apiKey,
                          @Value("${ai.iflytek.api-secret}") String apiSecret) {
        this.webClient = webClient;
        this.auth = new IFlytekAuth(apiKey, apiSecret);
    }

    @Override
    public EmotionResult analyze(String text) {
        throw new UnsupportedOperationException("文本分析请使用 DeepSeekAdapter");
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        if (audioData == null || audioData.length == 0) {
            return new EmotionResult("neutral", 0.3, "音频为空");
        }
        return callEmotionDetect(audioData);
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        byte[] audio = (input instanceof byte[]) ? (byte[]) input : new byte[0];
        log.info("[IFlytek] streamAnalyze start, audioBytes={}", audio.length);

        callback.onToken.accept(StreamChunk.raw("audio_decode", "正在解码音频..."));
        callback.onToken.accept(StreamChunk.raw("audio_denoise", "正在降噪处理..."));
        callback.onToken.accept(StreamChunk.raw("audio_segment", "正在语音分段..."));
        callback.onToken.accept(StreamChunk.raw("voice_detect", "正在检测情感..."));

        try {
            long started = System.currentTimeMillis();
            String url = auth.buildAuthUrl(ENDPOINT, PATH, HOST);
            log.info("[IFlytek] → POST {}", url);
            EmotionResult result = callEmotionDetect(audio);
            log.info("[IFlytek] ← ok latencyMs={} emotion={}", System.currentTimeMillis() - started, result.getEmotion());

            callback.onToken.accept(StreamChunk.raw("voice_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("[IFlytek] emotion detect failed", e);
            callback.onError.accept(e);
        }
    }

    private EmotionResult callEmotionDetect(byte[] audio) {
        Map<String, Object> body = new HashMap<>();
        Map<String, Object> header = new HashMap<>();
        header.put("app_id", appId);
        header.put("status", 3);
        body.put("header", header);

        Map<String, Object> parameter = new HashMap<>();
        Map<String, Object> dtsSe = new HashMap<>();
        Map<String, Object> dtsSeData = new HashMap<>();
        Map<String, Object> audioParam = new HashMap<>();
        audioParam.put("encoding", "raw");
        audioParam.put("sample_rate", 16000);
        audioParam.put("channels", 1);
        audioParam.put("bit_depth", 16);
        dtsSeData.put("audio", audioParam);
        dtsSe.put("dts_se", dtsSeData);
        parameter.put("dts_se", dtsSe);
        body.put("parameter", parameter);

        Map<String, Object> payload = new HashMap<>();
        Map<String, Object> audioData = new HashMap<>();
        audioData.put("audio", Base64.getEncoder().encodeToString(audio));
        audioData.put("encoding", "raw");
        audioData.put("sample_rate", 16000);
        audioData.put("status", 3);
        payload.put("audio", audioData);
        body.put("payload", payload);

        try {
            String payloadJson = objectMapper.writeValueAsString(body);
            String url = auth.buildAuthUrl(ENDPOINT, PATH, HOST);

            String responseBody = webClient.post()
                    .uri(url)
                    .header("Content-Type", "application/json")
                    .bodyValue(payloadJson)
                    .retrieve()
                    .onStatus(s -> s.isError(), r ->
                            r.bodyToMono(String.class).flatMap(b ->
                                    Mono.error(new RuntimeException("IFlytek HTTP " + r.statusCode() + " body=" + b))))
                    .bodyToMono(String.class)
                    .block();

            return parseResponse(responseBody);
        } catch (Exception e) {
            throw new RuntimeException("IFlytek emotion detect failed: " + e.getMessage(), e);
        }
    }

    private EmotionResult parseResponse(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return new EmotionResult("neutral", 0.3, "响应为空");
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            JsonNode header = root.path("header");
            if (header.has("code") && header.path("code").asInt() != 0) {
                String msg = header.path("message").asText("Unknown error");
                throw new RuntimeException("IFlytek API error: " + msg);
            }
            JsonNode payload = root.path("payload").path("dts_se").path("text");
            if (payload.isMissingNode() || payload.isNull()) {
                return new EmotionResult("neutral", 0.3, "未返回结果");
            }
            String rawText = payload.asText("");
            return parseTextResult(rawText);
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            log.warn("[IFlytek] parseResponse failed: {}", responseBody, e);
            throw new RuntimeException("IFlytek response parse failed: " + e.getMessage(), e);
        }
    }

    /**
     * 解析讯飞情感识别返回的 text 字段
     * 通用兜底逻辑：若返回 JSON 解析 emotion/confidence，否则按关键字映射
     */
    private EmotionResult parseTextResult(String rawText) {
        if (rawText.isBlank()) {
            return new EmotionResult("neutral", 0.3, "未返回结果");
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
        if (lower.contains("happy") || lower.contains("开心") || lower.contains("高兴")) {
            return new EmotionResult("happy", 0.7, rawText);
        }
        if (lower.contains("sad") || lower.contains("悲伤") || lower.contains("难过")) {
            return new EmotionResult("sad", 0.7, rawText);
        }
        if (lower.contains("angry") || lower.contains("愤怒") || lower.contains("生气")) {
            return new EmotionResult("angry", 0.7, rawText);
        }
        if (lower.contains("anxious") || lower.contains("焦虑")) {
            return new EmotionResult("anxious", 0.7, rawText);
        }
        return new EmotionResult("neutral", 0.5, rawText);
    }
}