package com.emocare.ai.adapter.qwen;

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
import com.emocare.ai.adapter.core.StreamPhase;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.util.Arrays;
import java.util.Base64;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;

/**
 * Qwen 语音识别适配器
 *
 * <p>使用阿里云百炼 DashScope qwen3-asr-flash 模型：
 * <a href="https://help.aliyun.com/zh/model-studio/developer-use">官方文档</a></p>
 *
 * 支持 Base64 音频输入，同时返回转写文本和情绪标签
 */
@Slf4j
@Component
public class QwenAdapter implements EmotionAnalyzer {

    private final String apiKey;
    private final String model;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public QwenAdapter(@Value("${ai.dashscope.api-key}") String apiKey,
                       @Value("${ai.dashscope.voice-model:qwen3-asr-flash}") String model) {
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
            return new EmotionResult("平静", 0.3, "音频为空", null);
        }
        return callAsr(audioData);
    }

    /**
     * 语音转写 + 情绪分析
     * qwen3-asr-flash 模型一次调用返回转写文本和情绪标签
     */
    public EmotionResult transcribeWithEmotion(byte[] audioData) {
        if (audioData == null || audioData.length == 0) {
            return new EmotionResult("平静", 0.3, "音频为空", null);
        }
        return callAsr(audioData);
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        byte[] audio = (input instanceof byte[]) ? (byte[]) input : new byte[0];
        log.info("[Qwen] streamAnalyze start, audioBytes={}", audio.length);

        if (audio == null || audio.length == 0) {
            EmotionResult empty = new EmotionResult("平静", 0.3, "音频为空", null);
            callback.onComplete.accept(empty);
            return;
        }

        callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "transcribe", "正在转写语音..."));
        try {
            long started = System.currentTimeMillis();
            EmotionResult result = callAsr(audio);
            log.info("[Qwen] ← ok latencyMs={} emotion={}", System.currentTimeMillis() - started, result.getEmotion());

            String transcription = result.getTranscription();
            String emotionText = result.getEmotion() != null ? result.getEmotion() : "平静";
            String description = String.format("%s — 情绪[%s]",
                transcription != null ? transcription : "（无转写内容）", emotionText);

            EmotionResult finalResult = new EmotionResult(
                result.getEmotion(),
                result.getConfidence(),
                description,
                transcription
            );

            callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "transcribe_done", transcription != null ? transcription : "（无转写内容）"));
            callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "voice_result", finalResult.getDescription()));
            callback.onComplete.accept(finalResult);
        } catch (Exception e) {
            log.error("[Qwen] ASR failed", e);
            callback.onError.accept(e);
        }
    }

    /**
     * 调用 qwen3-asr-flash 获取转写文本和情绪
     * 使用 DashScope MultiModalConversation SDK
     */
    private EmotionResult callAsr(byte[] audioData) {
        try {
            MultiModalConversation conv = new MultiModalConversation();

            String base64Audio = Base64.getEncoder().encodeToString(audioData);
            String audioUri = "data:audio/mp3;base64," + base64Audio;

            MultiModalMessage userMessage = MultiModalMessage.builder()
                    .role(Role.USER.getValue())
                    .content(Arrays.asList(
                            Collections.singletonMap("audio", audioUri)))
                    .build();

            MultiModalConversationParam param = MultiModalConversationParam.builder()
                    .apiKey(apiKey)
                    .model(model)
                    .message(userMessage)
                    .build();

            MultiModalConversationResult result = conv.call(param);

            log.info("[Qwen] ASR response: {}", result);

            return parseAsrResult(result);
        } catch (ApiException | NoApiKeyException | UploadFileException e) {
            log.error("[Qwen] ASR 调用失败: {}", e.getMessage());
            return new EmotionResult("平静", 0.3, "ASR 调用失败: " + e.getMessage(), null);
        } catch (Exception e) {
            log.error("[Qwen] ASR 调用异常: {}", e.getMessage());
            return new EmotionResult("平静", 0.3, "ASR 调用异常: " + e.getMessage(), null);
        }
    }

    /**
     * 解析 qwen3-asr-flash 返回结果
     * 返回结构: output.choices[].message.content[].text 和 annotations[].emotion
     */
    private EmotionResult parseAsrResult(MultiModalConversationResult result) {
        try {
            Object outputObj = result.getOutput();
            if (outputObj == null) {
                return new EmotionResult("平静", 0.3, "响应为空", null);
            }

            JsonNode outputNode = objectMapper.valueToTree(outputObj);
            JsonNode choices = outputNode.path("choices");
            if (choices.isMissingNode() || !choices.isArray() || choices.isEmpty()) {
                return new EmotionResult("平静", 0.3, "未返回 choices", null);
            }

            JsonNode message = choices.get(0).path("message");
            JsonNode content = message.path("content");

            String transcription = null;
            String emotion = "平静";
            double confidence = 0.5;

            if (content.isArray()) {
                for (JsonNode item : content) {
                    JsonNode textNode = item.path("text");
                    if (!textNode.isMissingNode() && !textNode.isNull()) {
                        transcription = textNode.asText();
                    }
                }
            }

            JsonNode annotations = message.path("annotations");
            if (!annotations.isMissingNode() && annotations.isArray()) {
                for (JsonNode ann : annotations) {
                    JsonNode emotionNode = ann.path("emotion");
                    if (!emotionNode.isMissingNode() && !emotionNode.isNull()) {
                        emotion = mapEmotionToChinese(emotionNode.asText());
                    }
                    JsonNode confidenceNode = ann.path("confidence");
                    if (!confidenceNode.isMissingNode() && !confidenceNode.isNull()) {
                        confidence = confidenceNode.asDouble(0.5);
                    }
                }
            }

            if (transcription == null || transcription.isBlank()) {
                return new EmotionResult(emotion, confidence, "（无转写内容）", null);
            }

            String description = String.format("%s — 情绪[%s]", transcription, emotion);
            return new EmotionResult(emotion, confidence, description, transcription);

        } catch (Exception e) {
            log.warn("[Qwen] parseAsrResult 解析失败: {}", e.getMessage());
            return new EmotionResult("平静", 0.3, "解析失败", null);
        }
    }

    /**
     * 将英文情绪标签映射为中文
     */
    private String mapEmotionToChinese(String emotion) {
        if (emotion == null) return "平静";
        return switch (emotion.toLowerCase()) {
            case "happy", "愉快" -> "开心";
            case "sad", "悲伤" -> "悲伤";
            case "angry", "愤怒" -> "愤怒";
            case "anxious", "焦虑" -> "焦虑";
            case "fear", "fearful", "恐惧" -> "恐惧";
            case "surprise", "surprised", "惊讶" -> "惊讶";
            case "disgust", "disgusted", "厌恶" -> "厌恶";
            case "neutral", "平静", "calm" -> "平静";
            default -> "平静";
        };
    }
}