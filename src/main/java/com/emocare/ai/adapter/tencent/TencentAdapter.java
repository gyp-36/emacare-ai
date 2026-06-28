package com.emocare.ai.adapter.tencent;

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

import java.time.Instant;
import java.util.Base64;
import java.util.HashMap;
import java.util.Map;

/**
 * 腾讯云人脸情绪识别适配器（真实调用）
 * 产品：iai.AnalyzeFace（人脸分析）
 * 文档：https://cloud.tencent.com/document/api/867/44989
 *
 * 流式输出：
 *   阶段1（RAW）：image_load → face_detect → face_landmark → face_classify 进度文本
 *   阶段2（EMOTION）：face_result + EmotionResult
 */
@Slf4j
@Component
public class TencentAdapter implements EmotionAnalyzer {

    private static final String HOST = "iai.tencentcloudapi.com";
    private static final String SERVICE = "iai";
    private static final String VERSION = "2020-03-04";
    private static final String ACTION = "AnalyzeFace";
    private static final String ENDPOINT = "https://" + HOST;

    private final TencentSigner signer;
    private final WebClient webClient;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.tencent.app-id}")
    private String appId;

    public TencentAdapter(@Qualifier("aiWebClient") WebClient webClient,
                          @Value("${ai.tencent.secret-id}") String secretId,
                          @Value("${ai.tencent.secret-key}") String secretKey) {
        this.webClient = webClient;
        this.signer = new TencentSigner(secretId, secretKey, SERVICE, HOST);
    }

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
        if (imageData == null || imageData.length == 0) {
            return new EmotionResult("neutral", 0.3, "图片为空");
        }
        String base64 = Base64.getEncoder().encodeToString(imageData);
        return callAnalyzeFace(base64);
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        String base64 = (input instanceof byte[])
                ? Base64.getEncoder().encodeToString((byte[]) input)
                : (String) input;
        int len = base64 == null ? 0 : base64.length();
        log.info("[Tencent] streamAnalyze start, base64Len={}", len);

        callback.onToken.accept(StreamChunk.raw("image_load", "加载图片..."));
        callback.onToken.accept(StreamChunk.raw("face_detect", "检测人脸..."));
        callback.onToken.accept(StreamChunk.raw("face_landmark", "提取关键点..."));
        callback.onToken.accept(StreamChunk.raw("face_classify", "表情分类..."));

        try {
            long started = System.currentTimeMillis();
            log.info("[Tencent] → POST {} Action={}", ENDPOINT, ACTION);
            EmotionResult result = callAnalyzeFace(base64);
            log.info("[Tencent] ← ok latencyMs={} emotion={}", System.currentTimeMillis() - started, result.getEmotion());

            callback.onToken.accept(StreamChunk.raw("face_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("[Tencent] AnalyzeFace failed", e);
            callback.onError.accept(e);
        }
    }

    private EmotionResult callAnalyzeFace(String base64Image) {
        Map<String, Object> body = new HashMap<>();
        body.put("Image", base64Image);
        body.put("ImageUrl", "");
        body.put("FaceModelVersion", "3.0");
        body.put("NeedFaceAttributes", 1);
        body.put("NeedUnDetectEl", 0);

        try {
            String payload = objectMapper.writeValueAsString(body);
            long timestamp = Instant.now().getEpochSecond();
            String authorization = signer.sign(ACTION, payload, timestamp);

            String responseBody = webClient.post()
                    .uri(ENDPOINT)
                    .header("Authorization", authorization)
                    .header("Content-Type", "application/json; charset=utf-8")
                    .header("Host", HOST)
                    .header("X-TC-Action", ACTION)
                    .header("X-TC-Version", VERSION)
                    .header("X-TC-Timestamp", String.valueOf(timestamp))
                    .bodyValue(payload)
                    .retrieve()
                    .onStatus(s -> s.isError(), r ->
                            r.bodyToMono(String.class).flatMap(b ->
                                    Mono.error(new RuntimeException("AnalyzeFace HTTP " + r.statusCode() + " body=" + b))))
                    .bodyToMono(String.class)
                    .block();

            return parseResponse(responseBody);
        } catch (Exception e) {
            throw new RuntimeException("Tencent AnalyzeFace call failed: " + e.getMessage(), e);
        }
    }

    private EmotionResult parseResponse(String responseBody) {
        if (responseBody == null || responseBody.isBlank()) {
            return new EmotionResult("neutral", 0.3, "响应为空");
        }
        try {
            JsonNode root = objectMapper.readTree(responseBody);
            if (root.has("Response")) {
                JsonNode resp = root.get("Response");
                JsonNode error = resp.get("Error");
                if (error != null && !error.isNull()) {
                    String msg = error.path("Message").asText("Unknown error");
                    throw new RuntimeException("Tencent API error: " + msg);
                }
                JsonNode faceShapes = resp.get("FaceShapes");
                if (faceShapes == null || !faceShapes.elements().hasNext()) {
                    return new EmotionResult("neutral", 0.3, "未检测到人脸");
                }
                JsonNode first = faceShapes.elements().next();
                JsonNode attrs = first.get("FaceAttributes");
                if (attrs == null) {
                    return new EmotionResult("neutral", 0.5, "未返回属性");
                }
                int expression = attrs.path("Expression").asInt(0);
                return mapExpression(expression);
            }
            return new EmotionResult("neutral", 0.3, "响应结构异常");
        } catch (RuntimeException re) {
            throw re;
        } catch (Exception e) {
            log.warn("[Tencent] parseResponse failed: {}", responseBody, e);
            throw new RuntimeException("Tencent response parse failed: " + e.getMessage(), e);
        }
    }

    private EmotionResult mapExpression(int expression) {
        return switch (expression) {
            case 1 -> new EmotionResult("happy", 0.80, "微笑");
            case 2 -> new EmotionResult("happy", 0.95, "大笑");
            default -> new EmotionResult("neutral", 0.60, "无明显表情");
        };
    }
}