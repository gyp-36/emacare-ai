package com.emocare.ai.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.qwen.QwenAdapter;
import com.emocare.ai.adapter.metrics.EmotionMetricsAnalyzer;
import com.emocare.ai.adapter.metrics.EmotionMetricsResult;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.config.MinIOConfig;
import com.emocare.ai.prompt.PromptTemplateProvider;
import com.emocare.ai.prompt.RoleStyleProvider;
import com.emocare.ai.service.MinIOService;
import com.emocare.ai.service.RollingSummaryService;
import com.emocare.ai.constant.RedisKeys;
import com.emocare.ai.dto.request.SendMessageRequest;
import com.emocare.ai.dto.vo.SseEvent;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.MessageAttachmentMapper;
import com.emocare.ai.service.ConversationService;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.MessagePersistWorker;
import com.emocare.ai.service.RedisCacheService;
import com.emocare.ai.service.StreamingChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.ai.chat.client.ChatClient;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.atomic.AtomicReference;

import jakarta.annotation.PostConstruct;

/**
 * 对话服务实现
 */
@Slf4j
@Service
public class ConversationServiceImpl implements ConversationService {

    private static final long SSE_TIMEOUT_MS = 60_000L;

    @Autowired
    private ConversationMapper conversationMapper;
    @Autowired
    private ConversationMessageMapper messageMapper;
    @Autowired
    private MessageAttachmentMapper attachmentMapper;
    @Autowired
    private EmotionAnalysisService analysisService;
    @Autowired
    private RedisCacheService redisCacheService;
    @Autowired
    private StreamingChatService streamingChatService;
    @Autowired
    private MessagePersistWorker persistWorker;
    @Autowired
    private DeepSeekAdapter deepSeekAdapter;
    @Autowired
    private QwenAdapter qwenAdapter;
    @Autowired
    private EmotionMetricsAnalyzer emotionMetricsAnalyzer;
    @Autowired
    private RoleStyleProvider roleStyleProvider;
    @Autowired
    private RollingSummaryService rollingSummaryService;
    @Autowired
    private MinIOService minIOService;
    @Autowired
    private MinIOConfig minIOConfig;
    @Autowired
    private PromptTemplateProvider promptTemplateProvider;
    @Autowired
    private ChatClient.Builder chatClientBuilder;

    private ChatClient chatClient;

    @PostConstruct
    public void init() {
        this.chatClient = chatClientBuilder.build();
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
    @Deprecated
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
        Long messageId = null;
        Long userMsgId = null;

        try {
            Conversation conversation = getConversation(conversationId, userId);
            if (conversation == null) {
                sendAndCompleteError(emitter, null, "对话不存在");
                return emitter;
            }

            int contentType = request.getContentType() != null ? request.getContentType() : 1;

            // 创建用户消息（文本/语音/面部模态都需要）
            if (contentType == StreamingChatService.CONTENT_TYPE_TEXT) {
                ConversationMessage userMsg = new ConversationMessage();
                userMsg.setConversationId(conversationId);
                userMsg.setUserId(userId);
                userMsg.setRole(1);
                userMsg.setContentType(contentType);
                userMsg.setTextContent(request.getTextContent() != null ? request.getTextContent() : "");
                userMsg.setCreateTime(LocalDateTime.now());
                messageMapper.insert(userMsg);
                userMsgId = userMsg.getId();

                conversation.setMessageCount(conversation.getMessageCount() + 1);
                conversation.setLastMessageTime(LocalDateTime.now());
                conversation.setUpdateTime(LocalDateTime.now());
                conversationMapper.updateById(conversation);

                // 首次发送文本消息且无标题时，自动生成标题
                if ((conversation.getTitle() == null || conversation.getTitle().isBlank())
                        && request.getTextContent() != null && !request.getTextContent().isBlank()) {
                    String genTitle = generateTitleFromText(request.getTextContent());
                    if (genTitle != null) {
                        conversation.setTitle(genTitle);
                        conversation.setUpdateTime(LocalDateTime.now());
                        conversationMapper.updateById(conversation);
                        log.info("自动生成了对话标题: conversationId={}, title={}", conversationId, genTitle);
                    }
                }
            } else {
                // 语音/面部模态：也需要创建用户消息来关联附件
                ConversationMessage userMsg = new ConversationMessage();
                userMsg.setConversationId(conversationId);
                userMsg.setUserId(userId);
                userMsg.setRole(1);
                userMsg.setContentType(contentType);
                userMsg.setTextContent("");
                userMsg.setCreateTime(LocalDateTime.now());
                messageMapper.insert(userMsg);
                userMsgId = userMsg.getId();

                conversation.setMessageCount(conversation.getMessageCount() + 1);
                conversation.setLastMessageTime(LocalDateTime.now());
                conversation.setUpdateTime(LocalDateTime.now());
                conversationMapper.updateById(conversation);
            }

            ConversationMessage placeholder = new ConversationMessage();
            placeholder.setConversationId(conversationId);
            placeholder.setUserId(userId);
            placeholder.setRole(2);
            placeholder.setContentType(contentType);
            placeholder.setTextContent("");
            placeholder.setCreateTime(LocalDateTime.now());
            messageMapper.insert(placeholder);
            messageId = placeholder.getId();
            final Long finalMessageId = messageId;

            String bufferKey = String.format(RedisKeys.CHAT_STREAM_BUFFER, messageId);
            Map<String, String> initFields = new HashMap<>();
            initFields.put("status", "accumulating");
            initFields.put("conversationId", String.valueOf(conversationId));
            initFields.put("contentType", String.valueOf(contentType));
            initFields.put("userId", String.valueOf(userId));
            if (userMsgId != null) {
                initFields.put("userMsgId", String.valueOf(userMsgId));
            }
            redisCacheService.putAllHash(bufferKey, initFields);
            redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

            Map<String, Object> startData = new HashMap<>();
            startData.put("messageId", messageId);
            startData.put("conversationId", conversationId);
            startData.put("contentType", contentType);
            safeSend(emitter, SseEvent.start(startData));

            emitter.onCompletion(() -> log.info("SSE 完成 messageId={}", finalMessageId));
            emitter.onTimeout(() -> {
                log.warn("SSE 超时 messageId={}", finalMessageId);
                safeSend(emitter, SseEvent.error(Map.of("messageId", finalMessageId, "code", "TIMEOUT", "message", "SSE 超时")));
                emitter.complete();
            });
            emitter.onError(e -> log.error("SSE 异常 messageId={}", finalMessageId, e));

            String token = StpUtil.getTokenValue();

            if (contentType == StreamingChatService.CONTENT_TYPE_TEXT) {
                // === 文本模态：两路独立调用 ===
                String userText = request.getTextContent() != null ? request.getTextContent() : "";

                // 1. 构建聊天 system prompt（角色风格 + 滚动摘要）
                int currentRisk = conversation.getRiskLevel() != null ? conversation.getRiskLevel() : 1;
                String roleStyle = roleStyleProvider.render(currentRisk);
                String rollingSummary = conversation.getRollingSummary();
                String systemPrompt = buildChatSystemPrompt(roleStyle, rollingSummary);

                // 2. 异步聊天流 → SSE chunk + interim_done
                AtomicLong chatSeq = new AtomicLong(0);
                StringBuilder chatAccText = new StringBuilder();
                AtomicBoolean chatDone = new AtomicBoolean(false);
                AtomicBoolean metricsDone = new AtomicBoolean(false);
                StreamingCallback chatCallback = new StreamingCallback(
                        chunk -> handleChunk(emitter, finalMessageId, conversationId, contentType, chunk, chatSeq, chatAccText, bufferKey),
                        result -> {
                            if (metricsDone.get()) {
                                // 两路均完成 → 发送 final done + 落库 + 关闭
                                completeConversation(emitter, finalMessageId, conversationId, contentType, bufferKey);
                            } else {
                                // 指标未完成 → 只发 interim_done
                                chatDone.set(true);
                                Map<String, Object> interimData = new HashMap<>();
                                interimData.put("messageId", finalMessageId);
                                interimData.put("fullText", chatAccText.toString());
                                interimData.put("hasEmotion", false);
                                safeSend(emitter, SseEvent.interimDone(interimData));
                                log.debug("interim_done sent messageId={}", finalMessageId);
                            }
                        },
                        error -> handleError(emitter, finalMessageId, error)
                );
                deepSeekAdapter.chatStream(systemPrompt, userText, chatCallback);

                // 3. 异步指标分析 → SSE emotion + risk（done + 落库 + 关闭由两路中最后完成者执行）
                List<String> recentTags = fetchRecentEmotionTags(conversationId);
                CompletableFuture.runAsync(() -> {
                    EmotionMetricsResult metrics = emotionMetricsAnalyzer.analyze(userText, rollingSummary, recentTags);
                    handleMetricsResult(emitter, finalMessageId, conversationId, contentType, metrics, bufferKey);
                    if (chatDone.get()) {
                        completeConversation(emitter, finalMessageId, conversationId, contentType, bufferKey);
                    } else {
                        metricsDone.set(true);
                    }
                }).exceptionally(ex -> {
                    log.warn("指标分析异步异常 messageId={}", finalMessageId, ex);
                    EmotionMetricsResult fallback = EmotionMetricsResult.builder()
                            .emotion("平静").confidence(0.0).riskLevel(1).source("FALLBACK")
                            .attentionPoints(Collections.emptyList()).trendKeywords(Collections.emptyList()).build();
                    handleMetricsResult(emitter, finalMessageId, conversationId, contentType, fallback, bufferKey);
                    if (chatDone.get()) {
                        completeConversation(emitter, finalMessageId, conversationId, contentType, bufferKey);
                    } else {
                        metricsDone.set(true);
                    }
                    return null;
                });

                // 4. 触发滚动摘要计数
                rollingSummaryService.onUserMessagePersisted(conversationId);
            } else {
                // === 语音/表情模态：使用 attachmentId 查询 URL ===
                Object adapterInput;
                switch (contentType) {
                    case StreamingChatService.CONTENT_TYPE_VOICE -> {
                        String voiceUrl = null;
                        if (request.getVoiceAttachmentId() != null) {
                            voiceUrl = queryAttachmentUrl(request.getVoiceAttachmentId());
                            log.info("[VOICE] using voiceAttachmentId={}, voiceUrl={}", request.getVoiceAttachmentId(), voiceUrl);
                        }
                        if (voiceUrl != null && !voiceUrl.isEmpty()) {
                            String objectName = extractObjectNameFromUrl(voiceUrl);
                            log.info("[VOICE] extracted objectName={}", objectName);
                            try {
                                adapterInput = minIOService.getFileAsBytes(objectName);
                            } catch (Exception e) {
                                log.error("[VOICE] MinIO 下载失败 objectName={}", objectName, e);
                                adapterInput = new byte[0];
                                safeSend(emitter, SseEvent.error(Map.of(
                                    "code", "FILE_NOT_FOUND",
                                    "message", "音频文件不存在或无法访问"
                                )));
                            }
                        } else {
                            log.warn("[VOICE] voiceUrl is null or empty, no audio to analyze");
                            adapterInput = new byte[0];
                        }
                    }
                    case StreamingChatService.CONTENT_TYPE_FACE -> {
                        // 优先使用 faceAttachmentId（强制），忽略 faceData
                        String faceUrl = null;
                        if (request.getFaceAttachmentId() != null) {
                            faceUrl = queryAttachmentUrl(request.getFaceAttachmentId());
                            log.info("[FACE] using faceAttachmentId={}, faceUrl={}", request.getFaceAttachmentId(), faceUrl);
                        } else if (request.getFaceData() != null && !request.getFaceData().isEmpty()) {
                            faceUrl = request.getFaceData();
                            log.info("[FACE] using faceData, faceUrl={}", faceUrl);
                        }
                        if (faceUrl != null && !faceUrl.isEmpty()) {
                            String objectName = extractObjectNameFromUrl(faceUrl);
                            log.info("[FACE] extracted objectName={}", objectName);
                            try {
                                adapterInput = minIOService.getFileAsBase64(objectName);
                            } catch (Exception e) {
                                log.error("[FACE] MinIO 下载失败 objectName={}", objectName, e);
                                adapterInput = "";
                                safeSend(emitter, SseEvent.error(Map.of(
                                    "code", "FILE_NOT_FOUND",
                                    "message", "图片文件不存在或无法访问"
                                )));
                            }
                        } else {
                            log.warn("[FACE] faceUrl is null or empty, no image to analyze");
                            adapterInput = "";
                        }
                    }
                    default ->
                            adapterInput = request.getTextContent() != null ? request.getTextContent() : "";
                }

                // 更新附件的消息ID关联（关联到用户消息）
                if (request.getVoiceAttachmentId() != null) {
                    updateAttachmentMessageId(request.getVoiceAttachmentId(), userMsgId);
                }
                if (request.getFaceAttachmentId() != null) {
                    updateAttachmentMessageId(request.getFaceAttachmentId(), userMsgId);
                }

                // 语音/表情模态：先转写，再生成 AI 回复
                if (contentType == StreamingChatService.CONTENT_TYPE_VOICE) {
                    // 1. 构建聊天 system prompt
                    int currentRisk = conversation.getRiskLevel() != null ? conversation.getRiskLevel() : 1;
                    String roleStyle = roleStyleProvider.render(currentRisk);
                    String rollingSummary = conversation.getRollingSummary();
                    String systemPrompt = buildChatSystemPrompt(roleStyle, rollingSummary);

                    // 2. 先用 QwenAdapter 转写语音
                    AtomicLong voiceSeq = new AtomicLong(0);
                    StringBuilder voiceAccText = new StringBuilder();
                    AtomicReference<String> transcriptionRef = new AtomicReference<>();
                    AtomicBoolean transcriptionDone = new AtomicBoolean(false);
                    AtomicBoolean chatDone = new AtomicBoolean(false);

                    StreamingCallback voiceCallback = new StreamingCallback(
                            chunk -> {
                                // 不推送转写过程到前端，静默处理
                            },
                            result -> {
                                // 转写完成，保存情绪和转写文本
                                if (result != null) {
                                    String emotionType = result.getEmotion();
                                    Double confidence = result.getConfidence();
                                    Integer riskLevel = mapConfidenceToRisk(confidence);
                                    String voiceText = result.getTranscription();
                                    transcriptionRef.set(voiceText);

                                    redisCacheService.putHash(bufferKey, "emotionType", emotionType == null ? "" : emotionType);
                                    redisCacheService.putHash(bufferKey, "confidence", confidence == null ? "" : String.valueOf(confidence));
                                    redisCacheService.putHash(bufferKey, "riskLevel", riskLevel == null ? "" : String.valueOf(riskLevel));
                                    redisCacheService.putHash(bufferKey, "analysisSource", "AI");
                                    redisCacheService.putHash(bufferKey, "voiceText", voiceText != null ? voiceText : "");
                                    redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

                                    Map<String, Object> emoData = new HashMap<>();
                                    emoData.put("messageId", finalMessageId);
                                    emoData.put("emotionType", emotionType);
                                    emoData.put("confidence", confidence);
                                    emoData.put("analysisSource", "AI");
                                    safeSend(emitter, SseEvent.emotion(emoData));

                                    Map<String, Object> riskData = new HashMap<>();
                                    riskData.put("messageId", finalMessageId);
                                    riskData.put("riskLevel", riskLevel);
                                    safeSend(emitter, SseEvent.risk(riskData));
                                }
                                transcriptionDone.set(true);

                                // 3. 转写完成后，调用 DeepSeek 生成 AI 回复
                                String transcription = transcriptionRef.get();
                                if (transcription != null && !transcription.isEmpty()) {
                                    AtomicLong chatSeq = new AtomicLong(0);
                                    StringBuilder chatAccText = new StringBuilder();

                                    StreamingCallback chatCallback = new StreamingCallback(
                                            chunk -> {
                                                // 推送 AI 回复 token
                                                handleChunk(emitter, finalMessageId, conversationId, contentType, chunk, chatSeq, chatAccText, bufferKey);
                                            },
                                            result2 -> {
                                                chatDone.set(true);
                                                // AI 回复完成，发送 done
                                                Map<String, Object> doneData = new HashMap<>();
                                                doneData.put("messageId", finalMessageId);
                                                doneData.put("conversationId", conversationId);
                                                doneData.put("contentType", contentType);
                                                doneData.put("fullText", chatAccText.toString());
                                                doneData.put("emotionType", result == null ? null : result.getEmotion());
                                                doneData.put("riskLevel", result == null ? null : mapConfidenceToRisk(result.getConfidence()));
                                                safeSend(emitter, SseEvent.done(doneData));
                                                redisCacheService.putHash(bufferKey, "status", "done");
                                                persistWorker.persistOnDone(finalMessageId);
                                                try { emitter.complete(); } catch (IllegalStateException ignore) {}
                                            },
                                            error -> handleError(emitter, finalMessageId, error)
                                    );
                                    deepSeekAdapter.chatStream(systemPrompt, transcription, chatCallback);
                                } else {
                                    // 无转写内容，直接结束
                                    Map<String, Object> doneData = new HashMap<>();
                                    doneData.put("messageId", finalMessageId);
                                    doneData.put("conversationId", conversationId);
                                    doneData.put("contentType", contentType);
                                    doneData.put("fullText", "");
                                    doneData.put("emotionType", result == null ? null : result.getEmotion());
                                    doneData.put("riskLevel", result == null ? null : mapConfidenceToRisk(result.getConfidence()));
                                    safeSend(emitter, SseEvent.done(doneData));
                                    redisCacheService.putHash(bufferKey, "status", "done");
                                    persistWorker.persistOnDone(finalMessageId);
                                    try { emitter.complete(); } catch (IllegalStateException ignore) {}
                                }
                            },
                            error -> handleError(emitter, finalMessageId, error)
                    );
                    qwenAdapter.streamAnalyze(voiceCallback, adapterInput);
                } else {
                    // 表情模态：继续使用原有的 dispatch 逻辑
                    AtomicLong seq = new AtomicLong(0);
                    StringBuilder accText = new StringBuilder();
                    StreamingCallback callback = new StreamingCallback(
                            chunk -> handleChunk(emitter, finalMessageId, conversationId, contentType, chunk, seq, accText, bufferKey),
                            result -> {
                                // 写入 Redis buffer 供 persistWorker 使用
                                if (result != null) {
                                    String emotionType = result.getEmotion();
                                    Double confidence = result.getConfidence();
                                    Integer riskLevel = mapConfidenceToRisk(confidence);
                                    redisCacheService.putHash(bufferKey, "emotionType", emotionType == null ? "" : emotionType);
                                    redisCacheService.putHash(bufferKey, "confidence", confidence == null ? "" : String.valueOf(confidence));
                                    redisCacheService.putHash(bufferKey, "riskLevel", riskLevel == null ? "" : String.valueOf(riskLevel));
                                    redisCacheService.putHash(bufferKey, "analysisSource", "AI");
                                    redisCacheService.putHash(bufferKey, "status", "done");

                                    Map<String, Object> emoData = new HashMap<>();
                                    emoData.put("messageId", finalMessageId);
                                    emoData.put("emotionType", emotionType);
                                    emoData.put("confidence", confidence);
                                    emoData.put("analysisSource", "AI");
                                    safeSend(emitter, SseEvent.emotion(emoData));

                                    Map<String, Object> riskData = new HashMap<>();
                                    riskData.put("messageId", finalMessageId);
                                    riskData.put("riskLevel", riskLevel);
                                    safeSend(emitter, SseEvent.risk(riskData));
                                }
                                Map<String, Object> doneData = new HashMap<>();
                                doneData.put("messageId", finalMessageId);
                                doneData.put("conversationId", conversationId);
                                doneData.put("contentType", contentType);
                                doneData.put("fullText", accText.toString());
                                doneData.put("emotionType", result == null ? null : result.getEmotion());
                                doneData.put("riskLevel", result == null ? null : mapConfidenceToRisk(result.getConfidence()));
                                safeSend(emitter, SseEvent.done(doneData));
                                persistWorker.persistOnDone(finalMessageId);
                                try { emitter.complete(); } catch (IllegalStateException ignore) {}
                            },
                            error -> handleError(emitter, finalMessageId, error)
                    );
                    streamingChatService.dispatch(token, userId, contentType, adapterInput, callback);
                }
            }

            return emitter;
        } catch (Exception ex) {
            log.error("streamMessage 启动失败 conversationId={} userId={}", conversationId, userId, ex);
            // 进入流式之前的失败：用户消息与占位都作废，避免空文本脏数据
            if (userMsgId != null) {
                try { messageMapper.deleteById(userMsgId); } catch (Exception ignore) {}
            }
            if (messageId != null) {
                try { messageMapper.deleteById(messageId); } catch (Exception ignore) {}
            }
            sendAndCompleteError(emitter, messageId, "流式消息启动失败");
            return emitter;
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
    private void handleError(SseEmitter emitter, Long messageId, Throwable error) {
        String errorMessage = error.getMessage() == null ? error.getClass().getSimpleName() : error.getMessage();

        // 将错误信息写入数据库的 text_content 字段
        if (messageId != null) {
            try {
                ConversationMessage updateMsg = new ConversationMessage();
                updateMsg.setId(messageId);
                updateMsg.setTextContent("AI错误: " + errorMessage);
                messageMapper.updateById(updateMsg);
            } catch (Exception e) {
                log.warn("保存错误信息到数据库失败 messageId={}: {}", messageId, e.getMessage());
            }
        }

        Map<String, Object> errData = new HashMap<>();
        errData.put("messageId", messageId);
        errData.put("code", "AI_ERROR");
        errData.put("message", errorMessage);
        safeSend(emitter, SseEvent.error(errData));
        // 正常 complete：error 事件已经先发给前端，避免 completeWithError 触发
        // Tomcat 异步 ERROR 分派（会重跑 Spring Security 整条 filter 链并打一大段堆栈）。
        try {
            emitter.complete();
        } catch (IllegalStateException ignore) {
        }
    }

    private void safeSend(SseEmitter emitter, SseEvent event) {
        try {
            emitter.send(event);
        } catch (IOException e) {
            log.debug("SSE send 失败（可能已断开）：{}", e.getMessage());
        } catch (IllegalStateException ignore) {
            // emitter 已被 complete，正常竞态，无需记录
        }
    }

    private void sendAndCompleteError(SseEmitter emitter, Long messageId, String message) {
        // 将错误信息写入数据库的 text_content 字段
        if (messageId != null) {
            try {
                ConversationMessage updateMsg = new ConversationMessage();
                updateMsg.setId(messageId);
                updateMsg.setTextContent("AI错误: " + message);
                messageMapper.updateById(updateMsg);
            } catch (Exception e) {
                log.warn("保存错误信息到数据库失败 messageId={}: {}", messageId, e.getMessage());
            }
        }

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

    // ==================== 新组件辅助方法 ====================

    /**
     * 构建聊天专用 system prompt：从 prompt/chat-system.md 模板注入角色风格 + 滚动摘要
     */
    private String buildChatSystemPrompt(String roleStyle, String rollingSummary) {
        Map<String, String> vars = new HashMap<>();
        vars.put("roleStyle", roleStyle.isBlank() ? "温暖、共情" : roleStyle);
        vars.put("rollingSummary", rollingSummary == null || rollingSummary.isBlank() ? "（尚无摘要，这是会话开头）" : rollingSummary);
        return promptTemplateProvider.render("chat-system", vars);
    }

    /**
     * 获取最近情绪标签，用于指标分析上下文
     */
    private List<String> fetchRecentEmotionTags(Long conversationId) {
        List<ConversationMessage> recent = messageMapper.selectRecent(conversationId, 3);
        if (recent == null || recent.isEmpty()) {
            return Collections.emptyList();
        }
        List<String> tags = new ArrayList<>();
        // selectRecent 返回按 create_time DESC，反转成从老到新
        java.util.Collections.reverse(recent);
        for (ConversationMessage msg : recent) {
            if (msg.getEmotionType() != null) {
                tags.add(msg.getEmotionType());
            }
        }
        return tags;
    }

    /**
     * 处理指标结果：写 Redis buffer + 推送 SSE emotion/risk/done + 落库
     */
    private void handleMetricsResult(SseEmitter emitter, Long messageId, Long conversationId,
                                      int contentType, EmotionMetricsResult metrics, String bufferKey) {
        if (metrics == null) {
            return;
        }

        // 写入 Redis buffer
        redisCacheService.putHash(bufferKey, "emotionType", metrics.getEmotion() == null ? "" : metrics.getEmotion());
        redisCacheService.putHash(bufferKey, "confidence", metrics.getConfidence() == null ? "" : String.valueOf(metrics.getConfidence()));
        redisCacheService.putHash(bufferKey, "riskLevel", metrics.getRiskLevel() == null ? "" : String.valueOf(metrics.getRiskLevel()));
        redisCacheService.putHash(bufferKey, "analysisSource", metrics.getSource() == null ? "AI" : metrics.getSource());
        redisCacheService.putHash(bufferKey, "status", "done");
        redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

        // SSE emotion
        Map<String, Object> emotionData = new HashMap<>();
        emotionData.put("messageId", messageId);
        emotionData.put("emotionType", metrics.getEmotion());
        emotionData.put("confidence", metrics.getConfidence());
        emotionData.put("analysisSource", metrics.getSource() == null ? "AI" : metrics.getSource());
        emotionData.put("attentionPoints", metrics.getAttentionPoints());
        safeSend(emitter, SseEvent.emotion(emotionData));

        // SSE risk
        Map<String, Object> riskData = new HashMap<>();
        riskData.put("messageId", messageId);
        riskData.put("riskLevel", metrics.getRiskLevel());
        riskData.put("source", "MODEL");
        safeSend(emitter, SseEvent.risk(riskData));
    }

    /**
     * 合并 EmotionChain 与 EmotionMetricsResult 的结果并发送 SSE 事件。
     * EmotionChain 提供: fusedEmotion, riskScore, riskLevel (多模态融合)
     * EmotionMetricsResult 提供: attentionPoints, trendKeywords (UI 展示数据)
     */
    private void handleMergedEmotionResult(SseEmitter emitter, Long messageId, Long conversationId,
                                           int contentType, EmotionMetricsResult metrics,
                                           EmotionContext chainCtx, String bufferKey) {
        if (metrics == null) {
            return;
        }

        // EmotionChain 优先级: fusedEmotion, riskLevel
        // EmotionMetricsResult 优先级: attentionPoints, trendKeywords
        String finalEmotion = (chainCtx != null && chainCtx.getFusedEmotion() != null)
                ? chainCtx.getFusedEmotion() : metrics.getEmotion();

        Integer finalRiskLevel = (chainCtx != null && chainCtx.getRiskLevel() != null)
                ? chainCtx.getRiskLevel().getCode() : metrics.getRiskLevel();

        String finalSource = (chainCtx != null) ? "CHAIN" : "MODEL";

        // 从 emotionMetricsResult 获取 UI 数据
        List<String> finalAttentionPoints = metrics.getAttentionPoints();
        List<String> finalTrendKeywords = metrics.getTrendKeywords();

        // 写入 Redis buffer
        redisCacheService.putHash(bufferKey, "emotionType", finalEmotion == null ? "" : finalEmotion);
        redisCacheService.putHash(bufferKey, "confidence", metrics.getConfidence() == null ? "" : String.valueOf(metrics.getConfidence()));
        redisCacheService.putHash(bufferKey, "riskLevel", finalRiskLevel == null ? "" : String.valueOf(finalRiskLevel));
        redisCacheService.putHash(bufferKey, "analysisSource", finalSource);
        redisCacheService.putHash(bufferKey, "status", "done");
        redisCacheService.expire(bufferKey, 30, TimeUnit.MINUTES);

        // SSE emotion 事件（保留 attentionPoints/trendKeywords）
        Map<String, Object> emotionData = new HashMap<>();
        emotionData.put("messageId", messageId);
        emotionData.put("emotionType", finalEmotion);
        emotionData.put("confidence", metrics.getConfidence());
        emotionData.put("analysisSource", finalSource);
        emotionData.put("attentionPoints", finalAttentionPoints);
        emotionData.put("trendKeywords", finalTrendKeywords);
        safeSend(emitter, SseEvent.emotion(emotionData));

        // SSE risk 事件
        Map<String, Object> riskData = new HashMap<>();
        riskData.put("messageId", messageId);
        riskData.put("riskLevel", finalRiskLevel);
        riskData.put("source", finalSource);
        safeSend(emitter, SseEvent.risk(riskData));
    }

    /**
     * 完成会话：两路（chat + metrics）均完成后调用。
     * 从 Redis 读取完整文本，发送 SSE done 事件、落库、关闭连接。
     */
    private void completeConversation(SseEmitter emitter, Long messageId, Long conversationId,
                                       int contentType, String bufferKey) {
        String fullText = str(redisCacheService.getHash(bufferKey, "text"));
        Map<String, Object> doneData = new HashMap<>();
        doneData.put("messageId", messageId);
        doneData.put("conversationId", conversationId);
        doneData.put("contentType", contentType);
        doneData.put("fullText", fullText != null ? fullText : "");

        Map<Object, Object> buffer = redisCacheService.getAllHash(bufferKey);
        if (buffer != null) {
            doneData.put("emotionType", str(buffer.get("emotionType")));
            String riskStr = str(buffer.get("riskLevel"));
            if (riskStr != null) {
                try { doneData.put("riskLevel", Integer.parseInt(riskStr)); }
                catch (NumberFormatException ignore) {}
            }
        }
        safeSend(emitter, SseEvent.done(doneData));
        persistWorker.persistOnDone(messageId);
        try {
            emitter.complete();
        } catch (IllegalStateException ignore) {
        }
    }

    private String str(Object o) {
        return o == null ? null : o.toString();
    }

    /**
     * 根据附件ID查询附件URL
     */
    private String queryAttachmentUrl(Long attachmentId) {
        if (attachmentId == null) return null;
        MessageAttachment attachment = attachmentMapper.selectById(attachmentId);
        return attachment != null ? attachment.getFileUrl() : null;
    }

    /**
     * 从URL中提取对象名称
     * URL格式: http://localhost:9000/attachment/image/20260630-091205-1-13.jpg
     * 返回: image/20260630-091205-1-13.jpg
     */
    private String extractObjectNameFromUrl(String url) {
        if (url == null || url.isEmpty()) return null;
        // 找到桶名后面的部分
        String bucketName = minIOConfig.getBucket();
        int bucketIndex = url.indexOf(bucketName);
        if (bucketIndex == -1) {
            return url;
        }
        int objectNameStart = bucketIndex + bucketName.length() + 1;
        if (objectNameStart >= url.length()) {
            return null;
        }
        return url.substring(objectNameStart);
    }

    /**
     * 更新附件的消息ID关联
     */
    private void updateAttachmentMessageId(Long attachmentId, Long messageId) {
        if (attachmentId == null || messageId == null) return;
        MessageAttachment attachment = new MessageAttachment();
        attachment.setId(attachmentId);
        attachment.setMessageId(messageId);
        attachmentMapper.updateById(attachment);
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

    @Override
    public Map<Long, List<MessageAttachment>> getAttachmentMapByMessageIds(List<Long> messageIds) {
        if (messageIds == null || messageIds.isEmpty()) {
            return Collections.emptyMap();
        }
        QueryWrapper<MessageAttachment> wrapper = new QueryWrapper<>();
        wrapper.in("message_id", messageIds)
               .eq("is_deleted", 0);
        List<MessageAttachment> attachments = attachmentMapper.selectList(wrapper);

        // 按 messageId 分组
        Map<Long, List<MessageAttachment>> attachmentMap = new HashMap<>();
        for (MessageAttachment att : attachments) {
            attachmentMap.computeIfAbsent(att.getMessageId(), k -> new ArrayList<>()).add(att);
        }
        return attachmentMap;
    }

    @Override
    @Transactional
    public boolean deleteMessage(Long conversationId, Long messageId, Long userId) {
        // Verify the message belongs to this conversation and user
        QueryWrapper<ConversationMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("id", messageId)
               .eq("conversation_id", conversationId)
               .eq("user_id", userId);
        ConversationMessage msg = messageMapper.selectOne(wrapper);
        if (msg == null) {
            return false;
        }
        // Soft delete via MyBatis-Plus @TableLogic
        messageMapper.deleteById(messageId);
        return true;
    }

    @Override
    @Transactional
    public int batchDeleteMessages(Long conversationId, List<Long> messageIds, Long userId) {
        if (messageIds == null || messageIds.isEmpty()) {
            return 0;
        }
        // Use LambdaUpdateWrapper to soft-delete all matching messages in one query
        return messageMapper.delete(
            new QueryWrapper<ConversationMessage>()
                .in("id", messageIds)
                .eq("conversation_id", conversationId)
                .eq("user_id", userId)
        );
    }

    @Override
    @Transactional
    public String generateConversationTitle(Long conversationId, Long userId) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return null;
        }
        // 查找第一条用户消息
        QueryWrapper<ConversationMessage> wrapper = new QueryWrapper<>();
        wrapper.eq("conversation_id", conversationId)
               .eq("user_id", userId)
               .eq("role", 1)
               .eq("is_deleted", 0)
               .orderByAsc("create_time")
               .last("LIMIT 1");
        ConversationMessage firstMsg = messageMapper.selectOne(wrapper);
        if (firstMsg == null || firstMsg.getTextContent() == null || firstMsg.getTextContent().isBlank()) {
            return null;
        }
        String title = generateTitleFromText(firstMsg.getTextContent());
        if (title == null || title.isBlank()) {
            return null;
        }
        conversation.setTitle(title);
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);
        return title;
    }

    /**
     * 调用 DeepSeek 根据用户文本生成对话标题
     */
    private String generateTitleFromText(String textContent) {
        try {
            String prompt = promptTemplateProvider.render("auto-title", Collections.emptyMap());
            String title = chatClient.prompt()
                    .system(prompt)
                    .user(textContent)
                    .call()
                    .content();
            if (title != null) {
                title = title.trim();
            }
            if (title == null || title.isBlank()) {
                return textContent.substring(0, Math.min(textContent.length(), 30));
            }
            return title;
        } catch (Exception e) {
            log.warn("自动标题生成失败: {}", e.getMessage());
            return textContent.substring(0, Math.min(textContent.length(), 30));
        }
    }
}
