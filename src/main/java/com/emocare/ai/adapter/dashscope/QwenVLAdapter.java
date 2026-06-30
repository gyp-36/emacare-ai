package com.emocare.ai.adapter.dashscope;

import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversation;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationParam;
import com.alibaba.dashscope.aigc.multimodalconversation.MultiModalConversationResult;
import com.alibaba.dashscope.common.MultiModalMessage;
import com.alibaba.dashscope.common.Role;
import com.alibaba.dashscope.exception.ApiException;
import com.alibaba.dashscope.exception.NoApiKeyException;
import com.alibaba.dashscope.exception.UploadFileException;
import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 阿里云百炼 QwenVL 视觉语言模型适配器
 * 使用官方 DashScope SDK
 * 模型：qwen-vl-max / qwen3-vl-flash / qwen3.7-plus
 *
 * 支持：
 * - 本地文件：file:///path/to/image.jpg
 * - HTTP URL：https://example.com/image.jpg
 * - OSS URL：oss://bucket/path/image.jpg
 */
@Slf4j
@Component
public class QwenVLAdapter implements EmotionAnalyzer {

    private final ObjectMapper objectMapper = new ObjectMapper();

    @Value("${ai.dashscope.api-key}")
    private String apiKey;

    @Value("${ai.dashscope.model:qwen-vl-max}")
    private String model;

    private static final String PROMPT = """
            你是一个温暖的朋友，正在通过视频通话观察对方的表情。请像朋友聊天一样，温柔地描述你看到的神情，用轻松亲切的语气给出情绪判断。

            要求：
            1. 描述要像朋友间的对话，自然不刻板
            2. 情绪判断（开心、平静、惊讶、悲伤、愤怒、恐惧、厌恶、焦虑等）
            3. 置信度（0.0-1.0）

            示例：
            - 如果对方在笑：可以说"看起来心情不错呀，是不是有什么开心的事？"
            - 如果对方眉头微蹙：可以说"感觉你有点担忧？最近怎么样？"
            - 如果对方表情平静：可以说"看起来挺放松的嘛"

            请严格以JSON格式返回，不要包含其他内容：
            {"emotion":"情绪类型","confidence":0.0-1.0,"description":"描述"}
            """;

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
            return new EmotionResult("平静", 0.3, "图片为空");
        }

        String imagePath = new String(imageData).trim();
        log.info("[QwenVL] extract: image={}", imagePath);

        return callAnalyze(imagePath);
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        String imagePath = null;

        if (input instanceof byte[] bytes) {
            imagePath = new String(bytes).trim();
        } else if (input instanceof String str) {
            imagePath = str.trim();
        }

        log.info("[QwenVL] streamAnalyze: image={}", imagePath);

        // Null/empty check - return fallback instead of calling API
        if (imagePath == null || imagePath.isEmpty()) {
            log.warn("[QwenVL] imagePath is null or empty, skipping analysis");
            EmotionResult fallback = new EmotionResult("平静", 0.3, "无有效图片");
            callback.onComplete.accept(fallback);
            return;
        }

        try {
            long started = System.currentTimeMillis();
            EmotionResult result = callAnalyze(imagePath);
            log.info("[QwenVL] ← ok latencyMs={} emotion={}", System.currentTimeMillis() - started, result.getEmotion());

            callback.onToken.accept(StreamChunk.raw("face_result", result.getDescription()));
            callback.onComplete.accept(result);
        } catch (Exception e) {
            log.error("[QwenVL] QwenVL analyze failed", e);
            callback.onError.accept(e);
        }
    }

    /**
     * 调用 QwenVL 分析图片
     * @param imagePath 图片路径或 URL（支持 file://, https://, oss://）
     */
    private EmotionResult callAnalyze(String imagePath) {
        try {
            MultiModalConversation conv = new MultiModalConversation();

            List<Map<String, Object>> content = new ArrayList<>();
            content.add(new HashMap<>());
            content.get(0).put("image", imagePath);
            content.add(new HashMap<>());
            content.get(1).put("text", PROMPT);

            MultiModalMessage userMessage = MultiModalMessage.builder()
                    .role(Role.USER.getValue())
                    .content(content)
                    .build();

            MultiModalConversationParam param = MultiModalConversationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .messages(Arrays.asList(userMessage))
                    .build();

            MultiModalConversationResult result = conv.call(param);

            Object textObj = result.getOutput().getChoices().get(0).getMessage().getContent().get(0).get("text");
            String responseText = textObj != null ? textObj.toString() : "";
            log.info("[QwenVL] response: {}", responseText);

            return parseResponse(responseText);
        } catch (ApiException | NoApiKeyException | UploadFileException e) {
            throw new RuntimeException("QwenVL call failed: " + e.getMessage(), e);
        } catch (Exception e) {
            throw new RuntimeException("QwenVL call failed: " + e.getMessage(), e);
        }
    }

    private EmotionResult parseResponse(String responseText) {
        if (responseText == null || responseText.isBlank()) {
            return new EmotionResult("平静", 0.3, "响应为空");
        }
        try {
            return parseEmotionFromJson(responseText.trim());
        } catch (Exception e) {
            log.warn("[QwenVL] parseResponse failed: {}", responseText, e);
            return extractFromText(responseText);
        }
    }

    private EmotionResult parseEmotionFromJson(String jsonStr) {
        try {
            JsonNode node = objectMapper.readTree(jsonStr);
            String emotion = node.path("emotion").asText("平静");
            double confidence = node.path("confidence").asDouble(0.5);
            String description = node.path("description").asText("");
            return new EmotionResult(emotion, confidence, description);
        } catch (Exception e) {
            log.warn("[QwenVL] parseEmotionFromJson failed, trying extraction: {}", jsonStr);
            return extractFromText(jsonStr);
        }
    }

    private EmotionResult extractFromText(String text) {
        String lower = text.toLowerCase();
        if (lower.contains("开心") || lower.contains("高兴") || lower.contains("happy") || lower.contains("joy")) {
            return new EmotionResult("开心", 0.7, text);
        } else if (lower.contains("悲伤") || lower.contains("伤心") || lower.contains("sad") || lower.contains("难过")) {
            return new EmotionResult("悲伤", 0.7, text);
        } else if (lower.contains("愤怒") || lower.contains("生气") || lower.contains("angry") || lower.contains("恼怒")) {
            return new EmotionResult("愤怒", 0.7, text);
        } else if (lower.contains("惊讶") || lower.contains("surprised") || lower.contains("震惊")) {
            return new EmotionResult("惊讶", 0.7, text);
        } else if (lower.contains("恐惧") || lower.contains("害怕") || lower.contains("fear") || lower.contains("恐怖")) {
            return new EmotionResult("恐惧", 0.7, text);
        } else if (lower.contains("厌恶") || lower.contains("disgust") || lower.contains("讨厌")) {
            return new EmotionResult("厌恶", 0.7, text);
        } else if (lower.contains("焦虑") || lower.contains("anxious") || lower.contains("紧张")) {
            return new EmotionResult("焦虑", 0.7, text);
        } else if (lower.contains("中性") || lower.contains("平静") || lower.contains("neutral") || lower.contains("平淡")) {
            return new EmotionResult("平静", 0.5, text);
        }
        return new EmotionResult("平静", 0.5, text);
    }
}