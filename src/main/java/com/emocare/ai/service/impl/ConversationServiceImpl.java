package com.emocare.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.metrics.EmotionMetricsAnalyzer;
import com.emocare.ai.adapter.metrics.EmotionMetricsResult;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.constant.RedisKeys;
import com.emocare.ai.dto.request.SendMessageRequest;
import com.emocare.ai.dto.vo.SseEvent;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.MessageAttachmentMapper;
import com.emocare.ai.prompt.RoleStyleProvider;
import com.emocare.ai.service.ConversationService;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.MessagePersistWorker;
import com.emocare.ai.service.RedisCacheService;
import com.emocare.ai.service.RollingSummaryService;
import com.emocare.ai.service.StreamingChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicLong;

/**
 * 对话服务实现
 */
@Slf4j
@Service
public class ConversationServiceImpl implements ConversationService {

    private static final long SSE_TIMEOUT_MS = 60_000L;

    private final ConversationMapper conversationMapper;
    private final ConversationMessageMapper messageMapper;
    private final MessageAttachmentMapper attachmentMapper;
    private final EmotionAnalysisService analysisService;
    private final RedisCacheService redisCacheService;
    private final StreamingChatService streamingChatService;
    private final MessagePersistWorker persistWorker;

    private DeepSeekAdapter deepSeekAdapter;
    private EmotionMetricsAnalyzer emotionMetricsAnalyzer;
    private RoleStyleProvider roleStyleProvider;
    private RollingSummaryService rollingSummaryService;

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setDeepSeekAdapter(DeepSeekAdapter deepSeekAdapter) {
        this.deepSeekAdapter = deepSeekAdapter;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setEmotionMetricsAnalyzer(EmotionMetricsAnalyzer emotionMetricsAnalyzer) {
        this.emotionMetricsAnalyzer = emotionMetricsAnalyzer;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setRoleStyleProvider(RoleStyleProvider roleStyleProvider) {
        this.roleStyleProvider = roleStyleProvider;
    }

    @org.springframework.beans.factory.annotation.Autowired(required = false)
    public void setRollingSummaryService(RollingSummaryService rollingSummaryService) {
        this.rollingSummaryService = rollingSummaryService;
    }

    public ConversationServiceImpl(ConversationMapper conversationMapper,
                                  ConversationMessageMapper messageMapper,
                                  MessageAttachmentMapper attachmentMapper,
                                  EmotionAnalysisService analysisService,
                                  RedisCacheService redisCacheService,
                                  StreamingChatService streamingChatService,
                                  MessagePersistWorker persistWorker) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.attachmentMapper = attachmentMapper;
        this.analysisService = analysisService;
        this.redisCacheService = redisCacheService;
        this.streamingChatService = streamingChatService;
        this.persistWorker = persistWorker;
    }

    @Override
    public Conversation createConversation(Long userId, String title) {
        Conversation conversation = new Conversation();
        conversation.setUserId(userId);
        conversation.setTitle(title);
        conversation.setStatus(1);
        conversation.setMessageCount(0);
        conversation.setCreateTime(LocalDateTime.now());
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.insert(conversation);
        return conversation;
    }

    @Override
    public Page<Conversation> getConversationList(Long userId, int pageNum, int pageSize) {
        Page<Conversation> page = new Page<>(pageNum, pageSize);
        QueryWrapper<Conversation> wrapper = new QueryWrapper<>();
        wrapper.eq("user_id", userId)
               .eq("is_deleted", 0)
               .orderByDesc("create_time");
        return conversationMapper.selectPage(page, wrapper);
    }

    @Override
    public Conversation getConversation(Long conversationId, Long userId) {
        QueryWrapper<Conversation> wrapper = new QueryWrapper<>();
        wrapper.eq("id", conversationId)
               .eq("user_id", userId)
               .eq("is_deleted", 0);
        return conversationMapper.selectOne(wrapper);
    }

    @Override
    @Transactional
    public Conversation updateConversation(Long conversationId, Long userId, String title, Integer status) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return null;
        }
        if (title != null) {
            conversation.setTitle(title);
        }
        if (status != null) {
            conversation.setStatus(status);
        }
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);
        return conversation;
    }

    @Override
    @Transactional
    public boolean deleteConversation(Long conversationId, Long userId) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return false;
        }

        // 使用逻辑删除
        conversationMapper.deleteById(conversationId);

        QueryWrapper<ConversationMessage> msgWrapper = new QueryWrapper<>();
        msgWrapper.eq("conversation_id", conversationId)
                  .eq("user_id", userId);
        List<ConversationMessage> messages = messageMapper.selectList(msgWrapper);
        for (ConversationMessage msg : messages) {
            // 删除消息的所有附件
            QueryWrapper<MessageAttachment> attWrapper = new QueryWrapper<>();
            attWrapper.eq("message_id", msg.getId());
            attachmentMapper.delete(attWrapper);
            // 使用逻辑删除消息
            messageMapper.deleteById(msg.getId());
        }

        return true;
    }

    @Override
    @Transactional
    public ConversationMessage sendMessage(Long conversationId, Long userId, Integer role,
                                           Integer contentType, String textContent,
                                           String emotionType, Double emotionConfidence, Integer riskLevel) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return null;
        }

        // 如果前端未传入分析结果，自动进行智能混合分析
        String finalEmotionType = emotionType;
        Double finalEmotionConfidence = emotionConfidence;
        Integer finalRiskLevel = riskLevel;
        String analysisSource = null;

        if (textContent != null && !textContent.isEmpty() && emotionType == null) {
            EmotionContext context = analysisService.analyze(userId, conversationId, textContent, null, null);
            finalEmotionType = context.getFusedEmotion();
            if (context.getTextResult() != null) {
                finalEmotionConfidence = context.getTextResult().getConfidence();
            }
            finalRiskLevel = context.getRiskLevel().getCode();
            analysisSource = context.getAnalysisSource();
        }

        ConversationMessage message = new ConversationMessage();
        message.setConversationId(conversationId);
        message.setUserId(userId);
        message.setRole(role);
        message.setContentType(contentType);
        message.setTextContent(textContent);
        message.setEmotionType(finalEmotionType);
        message.setEmotionConfidence(finalEmotionConfidence != null ? BigDecimal.valueOf(finalEmotionConfidence) : null);
        message.setRiskLevel(finalRiskLevel);
        message.setAnalysisSource(analysisSource);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);

        conversation.setMessageCount(conversation.getMessageCount() + 1);
        conversation.setLastMessageTime(LocalDateTime.now());
        if (finalEmotionType != null) {
            conversation.setEmotionType(finalEmotionType);
        }
        if (finalRiskLevel != null) {
            conversation.setRiskLevel(finalRiskLevel);
        }
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        return message;
    }

    @Override
    public SseEmitter streamMessage(Long conversationId, SendMessageRequest request, Long userId) {
        SseEmitter emitter = new SseEmitter(SSE_TIMEOUT_MS);

        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            sendAndCompleteError(emitter, null, "对话不存在");
            return emitter;
        }

        int contentType = request.getContentType() != null ? request.getContentType() : 1;

        // 文本(contentType=1)走两路编排;语音/表情保持原有 streamingChatService 流程
        if (contentType == 1 && deepSeekAdapter != null && emotionMetricsAnalyzer != null) {
            return streamMessageTwoStreams(emitter, conversationId, request, userId, contentType);
        }
        return streamMessageLegacy(emitter, conversationId, request, userId, contentType);
    }

    private SseEmitter streamMessageLegacy(SseEmitter emitter, Long conversationId, SendMessageRequest request,
                                           Long userId, int contentType) {
        ConversationMessage placeholder = new ConversationMessage();
        placeholder.setConversationId(conversationId);
        placeholder.setUserId(userId);
        placeholder.setRole(request.getRole());
        placeholder.setContentType(contentType);
        placeholder.setTextContent("");
        placeholder.setCreateTime(LocalDateTime.now());
        messageMapper.insert(placeholder);
        Long messageId = placeholder.getId();

        String bufferKey = String.format(RedisKeys.CHAT_STREAM_BUFFER, messageId);
        Map<String, String> initFields = new HashMap<>();
        initFields.put("status", "accumulating");
        initFields.put("conversationId", String.valueOf(conversationId));
        initFields.put("contentType", String.valueOf(contentType));
        redisCacheService.putAllHash(bufferKey, initFields);
        redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

        Map<String, Object> startData = new HashMap<>();
        startData.put("messageId", messageId);
        startData.put("conversationId", conversationId);
        startData.put("contentType", contentType);
        safeSend(emitter, SseEvent.start(startData));

        Object adapterInput;
        if (contentType == StreamingChatService.CONTENT_TYPE_VOICE) {
            adapterInput = StreamingChatService.decodeBase64(request.getVoiceData());
        } else if (contentType == StreamingChatService.CONTENT_TYPE_FACE) {
            adapterInput = StreamingChatService.decodeBase64(request.getFaceData());
        } else {
            adapterInput = request.getTextContent() != null ? request.getTextContent() : "";
        }

        AtomicLong seq = new AtomicLong(0);
        StringBuilder accText = new StringBuilder();
        AtomicLong finalMessageId = new AtomicLong(messageId);

        StreamingCallback callback = new StreamingCallback(
                chunk -> handleChunk(emitter, messageId, conversationId, contentType, chunk, seq, accText, bufferKey),
                result -> handleComplete(emitter, messageId, conversationId, contentType, result, bufferKey, accText, finalMessageId),
                error -> handleError(emitter, messageId, error)
        );

        emitter.onCompletion(() -> log.info("SSE 完成 messageId={}", messageId));
        emitter.onTimeout(() -> {
            log.warn("SSE 超时 messageId={}", messageId);
            safeSend(emitter, SseEvent.error(Map.of("messageId", messageId, "code", "TIMEOUT", "message", "SSE 超时")));
            emitter.complete();
        });
        emitter.onError(e -> log.error("SSE 异常 messageId={}", messageId, e));

        streamingChatService.dispatch(contentType, adapterInput, callback);
        return emitter;
    }

    /**
     * 文本两路编排:聊天流先推,完成后发 interim_done;指标流并行异步,完成后补 emotion/risk/done。
     */
    private SseEmitter streamMessageTwoStreams(SseEmitter emitter, Long conversationId, SendMessageRequest request,
                                               Long userId, int contentType) {
        try {
            ConversationMessage placeholder = new ConversationMessage();
            placeholder.setConversationId(conversationId);
            placeholder.setUserId(userId);
            placeholder.setRole(request.getRole());
            placeholder.setContentType(contentType);
            placeholder.setTextContent("");
            placeholder.setCreateTime(LocalDateTime.now());
            messageMapper.insert(placeholder);
            Long messageId = placeholder.getId();

            Map<String, Object> startData = new HashMap<>();
            startData.put("messageId", messageId);
            startData.put("conversationId", conversationId);
            startData.put("contentType", contentType);
            safeSend(emitter, SseEvent.start(startData));

            String styleFragment = roleStyleProvider != null
                    ? roleStyleProvider.render(currentRiskLevel(conversationId)) : "";
            String summary = currentSummary(conversationId);
            String systemPrompt = buildChatSystemPrompt(styleFragment, summary);
            String userText = request.getTextContent() == null ? "" : request.getTextContent();

            StringBuilder chatText = new StringBuilder();

            // 异步 A: 聊天流
            CompletableFuture<Void> chatFuture = CompletableFuture.runAsync(() -> {
                try {
                    deepSeekAdapter.chatStream(systemPrompt, userText, new StreamingCallback(
                            chunk -> {
                                String token = chunk.getToken();
                                chatText.append(token == null ? "" : token);
                                Map<String, Object> data = new HashMap<>();
                                data.put("messageId", messageId);
                                data.put("token", token);
                                safeSend(emitter, SseEvent.chunk(data));
                            },
                            result -> {
                                Map<String, Object> data = new HashMap<>();
                                data.put("messageId", messageId);
                                data.put("fullText", chatText.toString());
                                data.put("hasEmotion", false);
                                safeSend(emitter, SseEvent.interimDone(data));
                            },
                            err -> {
                                log.error("聊天流失败 messageId={}", messageId, err);
                                safeSend(emitter, SseEvent.error(Map.of(
                                        "messageId", messageId,
                                        "code", "CHAT_FAIL",
                                        "message", err.getMessage() == null ? err.getClass().getSimpleName() : err.getMessage())));
                                emitter.complete();
                            }
                    ));
                } catch (Exception e) {
                    log.error("chatStream 调用异常", e);
                    safeSend(emitter, SseEvent.error(Map.of(
                            "messageId", messageId,
                            "code", "CHAT_FAIL",
                            "message", e.getMessage() == null ? e.getClass().getSimpleName() : e.getMessage())));
                    emitter.complete();
                }
            });

            // 异步 B: 指标流
            CompletableFuture<EmotionMetricsResult> metricsFuture = CompletableFuture.supplyAsync(() ->
                    emotionMetricsAnalyzer.analyze(userText, summary, lastThreeEmotionTags(conversationId)));

            // 指标完成后补 emotion / risk / done
            metricsFuture.whenComplete((result, ex) -> {
                EmotionMetricsResult r = ex != null ? fallbackMetrics() : (result == null ? fallbackMetrics() : result);
                Map<String, Object> emotionData = new HashMap<>();
                emotionData.put("messageId", messageId);
                emotionData.put("emotionType", r.getEmotion());
                emotionData.put("confidence", r.getConfidence());
                emotionData.put("analysisSource", r.getSource());
                emotionData.put("attentionPoints", r.getAttentionPoints());
                safeSend(emitter, SseEvent.emotion(emotionData));

                Map<String, Object> riskData = new HashMap<>();
                riskData.put("messageId", messageId);
                riskData.put("riskLevel", r.getRiskLevel());
                riskData.put("source", "MODEL");
                safeSend(emitter, SseEvent.risk(riskData));

                Map<String, Object> doneData = new HashMap<>();
                doneData.put("messageId", messageId);
                doneData.put("conversationId", conversationId);
                doneData.put("contentType", contentType);
                doneData.put("fullText", chatText.toString());
                doneData.put("emotionType", r.getEmotion());
                doneData.put("riskLevel", r.getRiskLevel());
                safeSend(emitter, SseEvent.done(doneData));

                persistWorker.persistOnDone(messageId);
                try {
                    emitter.complete();
                } catch (IllegalStateException ignore) {
                }
            });

            emitter.onCompletion(() -> log.info("SSE 完成 messageId={}", messageId));
            emitter.onTimeout(() -> {
                log.warn("SSE 超时 messageId={}", messageId);
                safeSend(emitter, SseEvent.error(Map.of("messageId", messageId, "code", "TIMEOUT", "message", "SSE 超时")));
                emitter.complete();
            });
            emitter.onError(e -> log.error("SSE 异常 messageId={}", messageId, e));
        } catch (Exception e) {
            log.error("streamMessage 两路编排初始化失败", e);
            sendAndCompleteError(emitter, null, "INIT_FAIL: " + e.getMessage());
        }
        return emitter;
    }

    private String buildChatSystemPrompt(String styleFragment, String summary) {
        return """
                你是资深心理咨询专家。

                [基础设定]
                - 资深心理咨询从业背景,熟悉 CBT / 正念 / 危机干预基础;
                - 倾听优先,避免说教;先共情,再回应;
                - 涉及自伤 / 自杀 / 伤害他人等红线,立即给出求助渠道并报告危机。

                [当前风格]
                %s

                [会话滚动摘要]
                %s

                [回复约束]
                - 自然中文,口语化,分段不超过 3 句一段;
                - 不输出任何 JSON、不输出指标标签、不输出元数据;
                - 不重复用户的原话作为开场。
                """.formatted(styleFragment,
                summary == null || summary.isBlank() ? "（尚无摘要,这是会话开头）" : summary);
    }

    private int currentRiskLevel(Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        if (c == null || c.getRiskLevel() == null) return 1;
        return c.getRiskLevel();
    }

    private String currentSummary(Long conversationId) {
        Conversation c = conversationMapper.selectById(conversationId);
        return c == null ? null : c.getRollingSummary();
    }

    private List<String> lastThreeEmotionTags(Long conversationId) {
        List<ConversationMessage> recent = messageMapper.selectRecent(conversationId, 3);
        List<String> tags = new ArrayList<>();
        for (ConversationMessage m : recent) {
            if (m.getEmotionType() != null) tags.add(m.getEmotionType());
        }
        return tags;
    }

    private EmotionMetricsResult fallbackMetrics() {
        return EmotionMetricsResult.builder()
                .emotion("neutral")
                .confidence(0.0)
                .riskLevel(1)
                .attentionPoints(new ArrayList<>())
                .trendKeywords(new ArrayList<>())
                .source("FALLBACK")
                .build();
    }

    /**
     * 用户消息持久化后由 Controller 调用:异步递增 lastUserMsgCount,触发滚动摘要。
     */
    public void afterUserMessagePersisted(Long conversationId) {
        if (rollingSummaryService != null) {
            rollingSummaryService.onUserMessagePersisted(conversationId);
        }
    }

    private void handleChunk(SseEmitter emitter, Long messageId, Long conversationId, int contentType,
                              StreamChunk chunk, AtomicLong seq, StringBuilder accText, String bufferKey) {
        accText.append(chunk.getToken() == null ? "" : chunk.getToken());
        Map<String, Object> data = new HashMap<>();
        data.put("messageId", messageId);
        data.put("conversationId", conversationId);
        data.put("contentType", contentType);
        data.put("phase", chunk.getPhase() == null ? null : chunk.getPhase().name());
        data.put("stage", chunk.getStage());
        data.put("token", chunk.getToken());
        data.put("seq", seq.incrementAndGet());
        safeSend(emitter, SseEvent.chunk(data));

        redisCacheService.putHash(bufferKey, "text", accText.toString());
        redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);
    }

    private void handleComplete(SseEmitter emitter, Long messageId, Long conversationId, int contentType,
                                 EmotionResult result, String bufferKey, StringBuilder accText,
                                 AtomicLong finalMessageId) {
        if (result != null) {
            String emotionType = result.getEmotion();
            Double confidence = result.getConfidence();
            Integer riskLevel = mapConfidenceToRisk(confidence);

            redisCacheService.putHash(bufferKey, "emotionType", emotionType == null ? "" : emotionType);
            redisCacheService.putHash(bufferKey, "confidence", confidence == null ? "" : String.valueOf(confidence));
            redisCacheService.putHash(bufferKey, "riskLevel", riskLevel == null ? "" : String.valueOf(riskLevel));
            redisCacheService.putHash(bufferKey, "analysisSource", "AI");
            redisCacheService.putHash(bufferKey, "status", "done");
            redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

            Map<String, Object> emotionData = new HashMap<>();
            emotionData.put("messageId", messageId);
            emotionData.put("emotionType", emotionType);
            emotionData.put("confidence", confidence);
            emotionData.put("analysisSource", "AI");
            safeSend(emitter, SseEvent.emotion(emotionData));

            Map<String, Object> riskData = new HashMap<>();
            riskData.put("messageId", messageId);
            riskData.put("riskLevel", riskLevel);
            safeSend(emitter, SseEvent.risk(riskData));
        }

        Map<String, Object> doneData = new HashMap<>();
        doneData.put("messageId", messageId);
        doneData.put("conversationId", conversationId);
        doneData.put("contentType", contentType);
        doneData.put("fullText", accText.toString());
        doneData.put("emotionType", result == null ? null : result.getEmotion());
        doneData.put("riskLevel", result == null ? null : mapConfidenceToRisk(result.getConfidence()));
        safeSend(emitter, SseEvent.done(doneData));

        persistWorker.persistOnDone(finalMessageId.get());

        try {
            emitter.complete();
        } catch (IllegalStateException ignore) {
        }
    }

    private void handleError(SseEmitter emitter, Long messageId, Throwable error) {
        Map<String, Object> errData = new HashMap<>();
        errData.put("messageId", messageId);
        errData.put("code", "AI_ERROR");
        errData.put("message", error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage());
        safeSend(emitter, SseEvent.error(errData));
        try {
            emitter.completeWithError(error);
        } catch (IllegalStateException ignore) {
        }
    }

    private void safeSend(SseEmitter emitter, SseEvent event) {
        try {
            emitter.send(event);
        } catch (IOException | IllegalStateException e) {
            log.debug("SSE send 失败（可能已断开）：{}", e.getMessage());
        }
    }

    private void sendAndCompleteError(SseEmitter emitter, Long messageId, String message) {
        Map<String, Object> errData = new HashMap<>();
        errData.put("messageId", messageId);
        errData.put("code", "BAD_REQUEST");
        errData.put("message", message);
        safeSend(emitter, SseEvent.error(errData));
        try {
            emitter.complete();
        } catch (IllegalStateException ignore) {
        }
    }

    /**
     * 根据置信度反推风险等级（与 EmotionChain 同规则）：
     * ≥0.9 CRISIS, ≥0.7 HIGH, ≥0.4 MEDIUM, else LOW
     */
    private Integer mapConfidenceToRisk(Double confidence) {
        if (confidence == null) return 1;
        if (confidence >= 0.9) return 4;
        if (confidence >= 0.7) return 3;
        if (confidence >= 0.4) return 2;
        return 1;
    }

    @Override
    public Page<ConversationMessage> getMessageList(Long conversationId, Long userId, int pageNum, int pageSize) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return new Page<>(pageNum, pageSize);
        }

        Page<ConversationMessage> page = new Page<>(pageNum, pageSize);
        QueryWrapper<ConversationMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("conversation_id", conversationId)
               .eq("user_id", userId)
               .eq("is_deleted", 0)
               .orderByAsc("create_time");
        return messageMapper.selectPage(page, wrapper);
    }

    @Override
    public MessageAttachment addAttachment(Long messageId, Long userId, Integer fileType,
                                          String fileUrl, String fileName, Long fileSize, Integer duration) {
        MessageAttachment attachment = new MessageAttachment();
        attachment.setMessageId(messageId);
        attachment.setUserId(userId);
        attachment.setFileType(fileType);
        attachment.setFileUrl(fileUrl);
        attachment.setFileName(fileName);
        attachment.setFileSize(fileSize);
        attachment.setDuration(duration);
        attachment.setCreateTime(LocalDateTime.now());
        attachmentMapper.insert(attachment);
        return attachment;
    }

    @Override
    public List<MessageAttachment> getAttachmentList(Long messageId) {
        QueryWrapper<MessageAttachment> wrapper = new QueryWrapper<>();
        wrapper.eq("message_id", messageId)
                .eq("is_deleted", 0);
        return attachmentMapper.selectList(wrapper);
    }
}
