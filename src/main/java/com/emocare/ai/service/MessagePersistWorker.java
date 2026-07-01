package com.emocare.ai.service;

import com.emocare.ai.constant.RedisKeys;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.EmotionRecordMapper;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

/**
 * 异步落库 Worker
 * 流式 done 事件触发：从 Redis 读取累积字段 → UPDATE ec_conversation_message → UPDATE ec_conversation
 */
@Slf4j
@Component
public class MessagePersistWorker {

    private final RedisCacheService redis;
    private final ConversationMessageMapper messageMapper;
    private final ConversationMapper conversationMapper;
    private final EmotionRecordMapper emotionRecordMapper;

    public MessagePersistWorker(RedisCacheService redis,
                                 ConversationMessageMapper messageMapper,
                                 ConversationMapper conversationMapper,
                                 EmotionRecordMapper emotionRecordMapper) {
        this.redis = redis;
        this.messageMapper = messageMapper;
        this.conversationMapper = conversationMapper;
        this.emotionRecordMapper = emotionRecordMapper;
    }

    @Async("taskExecutor")
    public void persistOnDone(Long messageId) {
        if (messageId == null) return;

        String lockKey = String.format(RedisKeys.CHAT_STREAM_LOCK, messageId);
        String token = UUID.randomUUID().toString();
        if (!Boolean.TRUE.equals(redis.setIfAbsent(lockKey, token, 30, java.util.concurrent.TimeUnit.SECONDS))) {
            log.info("messageId={} 正在落库或已落库，跳过", messageId);
            return;
        }

        try {
            String bufferKey = String.format(RedisKeys.CHAT_STREAM_BUFFER, messageId);
            Map<Object, Object> buffer = redis.getAllHash(bufferKey);
            if (buffer == null || buffer.isEmpty()) {
                log.warn("messageId={} 缓冲为空，无内容可落库", messageId);
                return;
            }

            String fullText = str(buffer.get("text"));
            String emotionType = str(buffer.get("emotionType"));
            String confidenceStr = str(buffer.get("confidence"));
            String riskLevelStr = str(buffer.get("riskLevel"));
            String analysisSource = str(buffer.get("analysisSource"));
            String conversationIdStr = str(buffer.get("conversationId"));
            String userIdStr = str(buffer.get("userId"));
            String contentTypeStr = str(buffer.get("contentType"));
            String voiceTextFromRedis = str(buffer.get("voiceText"));
            String userMsgIdStr = str(buffer.get("userMsgId"));

            ConversationMessage update = new ConversationMessage();
            update.setId(messageId);
            update.setTextContent(fullText);
            update.setEmotionType(emotionType);
            if (confidenceStr != null) {
                try {
                    update.setEmotionConfidence(new BigDecimal(confidenceStr));
                } catch (NumberFormatException ignore) {
                }
            }
            if (riskLevelStr != null) {
                try {
                    update.setRiskLevel(Integer.parseInt(riskLevelStr));
                } catch (NumberFormatException ignore) {
                }
            }
            update.setAnalysisSource(analysisSource);
            messageMapper.updateById(update);
            log.info("messageId={} AI回复字段已更新：emotion={}, risk={}", messageId, emotionType, riskLevelStr);

            // 同步回填用户消息的 textContent（语音转写 / 图片情绪标记）
            if (userMsgIdStr != null) {
                String userTextContent = null;
                if ("2".equals(contentTypeStr)) {
                    userTextContent = voiceTextFromRedis;
                } else if ("3".equals(contentTypeStr)) {
                    if (emotionType != null && !emotionType.isEmpty()) {
                        String conf = confidenceStr != null ? confidenceStr : "0";
                        userTextContent = "[图片情绪：" + emotionType + "，置信度 " + conf + "]";
                    } else {
                        userTextContent = "[图片消息]";
                    }
                }
                if (userTextContent != null && !userTextContent.isEmpty()) {
                    ConversationMessage userMsgUpdate = new ConversationMessage();
                    userMsgUpdate.setId(Long.parseLong(userMsgIdStr));
                    userMsgUpdate.setTextContent(userTextContent);
                    messageMapper.updateById(userMsgUpdate);
                    log.info("userMsgId={} 用户消息textContent已回填", userMsgIdStr);
                }
            }

            if (conversationIdStr != null) {
                try {
                    Long conversationId = Long.parseLong(conversationIdStr);
                    Conversation conv = conversationMapper.selectById(conversationId);
                    if (conv != null) {
                        conv.setMessageCount(conv.getMessageCount() + 1);
                        conv.setLastMessageTime(LocalDateTime.now());
                        if (emotionType != null) {
                            conv.setEmotionType(emotionType);
                        }
                        if (riskLevelStr != null) {
                            try {
                                conv.setRiskLevel(Integer.parseInt(riskLevelStr));
                            } catch (NumberFormatException ignore) {
                            }
                        }
                        conv.setUpdateTime(LocalDateTime.now());
                        conversationMapper.updateById(conv);
                        log.info("conversationId={} 聚合字段已更新", conversationId);
                    }
                } catch (NumberFormatException ignore) {
                }
            }

            // 保存情绪记录到 ec_emotion_record
            if (userIdStr != null && emotionType != null) {
                try {
                    // 对于语音消息，input_content 应为 ASR 转写文本，而非 AI 流式响应
                    String inputContent = fullText;
                    if ("2".equals(contentTypeStr)) {
                        ConversationMessage msg = messageMapper.selectById(messageId);
                        if (msg != null && msg.getTextContent() != null && !msg.getTextContent().isEmpty()) {
                            inputContent = msg.getTextContent();
                        } else if (voiceTextFromRedis != null && !voiceTextFromRedis.isEmpty()) {
                            inputContent = voiceTextFromRedis;
                        } else {
                            inputContent = "[语音消息]";
                        }
                    }
                    EmotionRecord record = new EmotionRecord();
                    record.setUserId(Long.parseLong(userIdStr));
                    if (contentTypeStr != null) {
                        record.setInputType(Integer.parseInt(contentTypeStr));
                    }
                    record.setInputContent(inputContent);
                    record.setTextEmotion(emotionType);
                    if (confidenceStr != null) {
                        try {
                            record.setTextConfidence(new Double(confidenceStr));
                        } catch (NumberFormatException ignore) {
                        }
                    }
                    record.setFusedEmotion(emotionType);
                    if (riskLevelStr != null) {
                        try {
                            record.setRiskLevel(Integer.parseInt(riskLevelStr));
                        } catch (NumberFormatException ignore) {
                        }
                    }
                    // riskScore 设为 null，由其他流程补充
                    record.setCreateTime(LocalDateTime.now());
                    emotionRecordMapper.insert(record);
                    log.info("messageId={} 情绪记录已保存：emotion={}", messageId, emotionType);
                } catch (Exception e) {
                    log.error("messageId={} 情绪记录保存失败", messageId, e);
                }
            }

            redis.delete(bufferKey);
            log.info("messageId={} 落库完成，缓冲已清理", messageId);
        } catch (Exception e) {
            log.error("messageId={} 异步落库失败", messageId, e);
        } finally {
            redis.delete(lockKey);
        }
    }

    private String str(Object o) {
        return o == null ? null : o.toString();
    }
}