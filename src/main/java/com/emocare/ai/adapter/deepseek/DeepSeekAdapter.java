package com.emocare.ai.adapter.deepseek;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamPhase;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.prompt.PromptTemplateProvider;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Component;
import reactor.core.publisher.Flux;

import java.util.Map;

/**
 * DeepSeek 文本情绪分析适配器（基于 Spring AI 1.1.2 ChatClient）
 * 流式输出：阶段 1 推送 LLM token，阶段 2 推送结构化情绪结果
 */
@Slf4j
@Component
public class DeepSeekAdapter implements EmotionAnalyzer {

    private static final String SYSTEM_PROMPT =
            "你是中文情绪分析助手。分析用户文本的情绪，输出 JSON（无 Markdown）：" +
            "{\"emotion\":\"开心|悲伤|焦虑|愤怒|平静|愉悦|恐惧|惊讶|厌恶\",\"confidence\":0.0~1.0,\"description\":\"一句话描述\"}";

    private final ChatClient chatClient;
    private final PromptTemplateProvider promptTemplateProvider;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public DeepSeekAdapter(ChatClient.Builder builder, PromptTemplateProvider promptTemplateProvider) {
        this.chatClient = builder.build();
        this.promptTemplateProvider = promptTemplateProvider;
    }

    @Override
    public EmotionResult analyze(String text) {
        String json = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(text)
                .call()
                .content();
        return parseJson(json);
    }

    @Override
    public void streamAnalyze(StreamingCallback callback, Object input) {
        String text = (String) input;
        log.info("[DeepSeek] streamAnalyze start, textLen={}", text == null ? 0 : text.length());
        Flux<String> flux = chatClient.prompt()
                .system(SYSTEM_PROMPT)
                .user(text)
                .stream()
                .content();

        StringBuilder acc = new StringBuilder();
        flux.subscribe(
                token -> {
                    acc.append(token);
                    log.debug("[DeepSeek] token: {}", token);
                    callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "llm_token", token));
                },
                err -> {
                    log.error("DeepSeek 流式调用失败", err);
                    callback.onError.accept(err);
                },
                () -> callback.onComplete.accept(parseJson(acc.toString()))
        );
    }

    @Override
    public EmotionResult detect(byte[] audioData) {
        throw new UnsupportedOperationException("语音检测请使用 IFlytekAdapter");
    }

    @Override
    public EmotionResult extract(byte[] imageData) {
        throw new UnsupportedOperationException("表情提取请使用 TencentAdapter");
    }

    /**
     * 生成文本内容（不做 JSON 解析）
     * 用于疏导文本、建议等非结构化文本生成
     *
     * @param prompt 用户输入的 prompt
     * @return AI 生成的原始文本
     */
    public String generateText(String prompt) {
        String systemPrompt = promptTemplateProvider.render("text-generator", Map.of());
        return chatClient.prompt()
                .system(systemPrompt)
                .user(prompt)
                .call()
                .content();
    }

    /**
     * 聊天专用流式调用。模型只输出自然语言回复,不输出 JSON 指标。
     * systemPrompt 由调用方拼接(角色片段 + 滚动摘要),实现关注 prompt 注入与 token 推送。
     *
     * @param systemPrompt  完整 system 片段,允许包含 \n\n 与角色指令
     * @param userText      用户当前发言
     * @param callback      token / complete / error 回调
     */
    public void chatStream(String systemPrompt, String userText, StreamingCallback callback) {
        chatClient.prompt()
                .system(systemPrompt)
                .user(userText)
                .stream()
                .content()
                .subscribe(
                        token -> callback.onToken.accept(new StreamChunk(StreamPhase.RAW, "chat_token", token)),
                        err -> {
                            log.error("DeepSeek 聊天流式调用失败", err);
                            callback.onError.accept(err);
                        },
                        () -> callback.onComplete.accept(null)
                );
    }

    private EmotionResult parseJson(String content) {
        if (content == null || content.isBlank()) {
            return new EmotionResult("平静", 0.5, "无法解析情绪");
        }
        try {
            String trimmed = content.trim();
            int start = trimmed.indexOf('{');
            int end = trimmed.lastIndexOf('}');
            if (start >= 0 && end > start) {
                trimmed = trimmed.substring(start, end + 1);
            }
            JsonNode node = objectMapper.readTree(trimmed);
            String emotion = node.path("emotion").asText("平静");
            double confidence = node.path("confidence").asDouble(0.5);
            String description = node.path("description").asText("");
            return new EmotionResult(emotion, confidence, description);
        } catch (Exception e) {
            log.warn("DeepSeek 情绪 JSON 解析失败，降级返回平静：{}", content, e);
            return new EmotionResult("平静", 0.5, content);
        }
    }
}