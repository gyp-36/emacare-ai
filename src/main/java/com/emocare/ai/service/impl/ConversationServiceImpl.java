package com.emocare.ai.service.impl;

import cn.dev33.satoken.stp.StpUtil;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamChunk;
import com.emocare.ai.adapter.core.StreamingCallback;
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
import com.emocare.ai.service.ConversationService;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.MessagePersistWorker;
import com.emocare.ai.service.RedisCacheService;
import com.emocare.ai.service.StreamingChatService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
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
        Long messageId = null;
        Long userMsgId = null;

        try {
            Conversation conversation = getConversation(conversationId, userId);
            if (conversation == null) {
                sendAndCompleteError(emitter, null, "对话不存在");
                return emitter;
            }

            int contentType = request.getContentType() != null ? request.getContentType() : 1;

            // 仅文本模态入库用户消息；语音/面部留待 attachments 表统一处理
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
            switch (contentType) {
                case StreamingChatService.CONTENT_TYPE_VOICE ->
                        adapterInput = StreamingChatService.decodeBase64(request.getVoiceData());
                case StreamingChatService.CONTENT_TYPE_FACE ->
                        adapterInput = StreamingChatService.decodeBase64(request.getFaceData());
                default ->
                        adapterInput = request.getTextContent() != null ? request.getTextContent() : "";
            }

            AtomicLong seq = new AtomicLong(0);
            StringBuilder accText = new StringBuilder();
            final Long capturedMessageId = messageId;
            AtomicLong finalMessageId = new AtomicLong(capturedMessageId);

            StreamingCallback callback = new StreamingCallback(
                    chunk -> handleChunk(emitter, capturedMessageId, conversationId, contentType, chunk, seq, accText, bufferKey),
                    result -> handleComplete(emitter, capturedMessageId, conversationId, contentType, result, bufferKey, accText, finalMessageId),
                    error -> handleError(emitter, capturedMessageId, error)
            );

            emitter.onCompletion(() -> log.info("SSE 完成 messageId={}", capturedMessageId));
            emitter.onTimeout(() -> {
                log.warn("SSE 超时 messageId={}", capturedMessageId);
                safeSend(emitter, SseEvent.error(Map.of("messageId", capturedMessageId, "code", "TIMEOUT", "message", "SSE 超时")));
                emitter.complete();
            });
            Long finalMessageId1 = messageId;
            emitter.onError(e -> log.error("SSE 异常 messageId={}", finalMessageId1, e));

            // 在异步调用前捕获 SaToken token，以便在异步线程中恢复上下文
            String token = StpUtil.getTokenValue();
            streamingChatService.dispatch(token, userId, contentType, adapterInput, callback);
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
}
