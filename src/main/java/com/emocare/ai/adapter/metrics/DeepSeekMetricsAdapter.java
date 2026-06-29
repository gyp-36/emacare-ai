package com.emocare.ai.adapter.metrics;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 基于 Spring AI ChatClient 的指标实现。同步阻塞 + 超时控制。
 * 返回结果永不 null;解析失败或超时时返回 FALLBACK 兜底。
 */
@Slf4j
@Component
public class DeepSeekMetricsAdapter implements EmotionMetricsAnalyzer {

    private static final String SYSTEM_PROMPT = """
            你是资深心理分析师。基于【用户当前发言】与【会话摘要】+【最近情绪标签】,输出严格 JSON:
            {
              "emotion": "开心|悲伤|焦虑|恐惧|愤怒|平静",
              "confidence": 0.00~1.00,
              "riskLevel": 1|2|3|4,
              "attentionPoints": ["..."],
              "trendKeywords": ["..."]
            }
            要求:
            - emotion 情绪标签必须使用中文：开心|悲伤|焦虑|恐惧|愤怒|平静;
            - riskLevel = 1(低) / 2(中) / 3(高) / 4(极高危机);
            - 不要返回 JSON 外的任何字符;不要 Markdown 代码块。
            """;

    private final ChatClient chatClient;
    private final Duration timeout;
    private final ObjectMapper objectMapper = new ObjectMapper();

    @Autowired
    public DeepSeekMetricsAdapter(ChatClient.Builder builder,
                                  @Value("${emocare.metrics.timeout-ms:5000}")
                                  long timeoutMs) {
        this.chatClient = builder.build();
        this.timeout = Duration.ofMillis(timeoutMs);
    }

    /** 测试用构造器 */
    DeepSeekMetricsAdapter(ChatClient chatClient, Duration timeout) {
        this.chatClient = chatClient;
        this.timeout = timeout;
    }

    @Override
    public EmotionMetricsResult analyze(String userText, String rollingSummary, List<String> lastEmotionTags) {
        String userPrompt = buildUserPrompt(userText, rollingSummary, lastEmotionTags);
        try {
            List<String> chunks = chatClient.prompt()
                    .system(SYSTEM_PROMPT)
                    .user(userPrompt)
                    .stream()
                    .content()
                    .collectList()
                    .block(timeout);
            String raw = chunks == null ? null : String.join("", chunks);
            return parseOrFallback(raw, "AI");
        } catch (Exception e) {
            log.warn("指标调用失败,返回兜底: {}", e.getMessage());
            return fallback();
        }
    }

    private String buildUserPrompt(String userText, String summary, List<String> tags) {
        StringBuilder sb = new StringBuilder();
        sb.append("【用户当前发言】\n").append(userText).append("\n\n");
        sb.append("【会话滚动摘要】\n").append(summary == null || summary.isBlank() ? "（无）" : summary).append("\n\n");
        sb.append("【最近 3 条情绪标签】\n");
        if (tags == null || tags.isEmpty()) {
            sb.append("（无）");
        } else {
            int n = 1;
            for (String tag : tags) {
                sb.append(n++).append(". ").append(tag).append("\n");
            }
        }
        return sb.toString();
    }

    private EmotionMetricsResult parseOrFallback(String raw, String source) {
        if (raw == null || raw.isBlank()) {
            return fallback();
        }
        try {
            String json = extractJson(raw);
            JsonNode node = objectMapper.readTree(json);
            return EmotionMetricsResult.builder()
                    .emotion(textOr(node, "emotion", "平静"))
                    .confidence(node.path("confidence").isMissingNode() ? 0.0 : node.get("confidence").asDouble())
                    .riskLevel(node.path("riskLevel").isMissingNode() ? 1 : node.get("riskLevel").asInt())
                    .attentionPoints(stringList(node.get("attentionPoints")))
                    .trendKeywords(stringList(node.get("trendKeywords")))
                    .source(source)
                    .build();
        } catch (Exception e) {
            log.warn("指标 JSON 解析失败,原始内容: {}", raw);
            return fallback();
        }
    }

    private static String extractJson(String raw) {
        int start = raw.indexOf('{');
        int end = raw.lastIndexOf('}');
        if (start < 0 || end < 0 || end <= start) {
            throw new IllegalStateException("no JSON object in LLM output");
        }
        return raw.substring(start, end + 1);
    }

    private static String textOr(JsonNode node, String field, String def) {
        return node.path(field).isMissingNode() || node.get(field).isNull() ? def : node.get(field).asText();
    }

    private static List<String> stringList(JsonNode arr) {
        if (arr == null || !arr.isArray()) return Collections.emptyList();
        List<String> out = new ArrayList<>();
        arr.forEach(n -> out.add(n.asText()));
        return out;
    }

    private EmotionMetricsResult fallback() {
        return EmotionMetricsResult.builder()
                .emotion("平静")
                .confidence(0.0)
                .riskLevel(1)
                .attentionPoints(Collections.emptyList())
                .trendKeywords(Collections.emptyList())
                .source("FALLBACK")
                .build();
    }
}