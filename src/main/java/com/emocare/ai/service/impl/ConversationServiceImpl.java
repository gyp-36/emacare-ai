package com.emocare.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.MessageAttachmentMapper;
import com.emocare.ai.service.ConversationService;
import com.emocare.ai.service.EmotionAnalysisService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 对话服务实现
 */
@Service
public class ConversationServiceImpl implements ConversationService {

    private final ConversationMapper conversationMapper;
    private final ConversationMessageMapper messageMapper;
    private final MessageAttachmentMapper attachmentMapper;
    private final EmotionAnalysisService analysisService;

    public ConversationServiceImpl(ConversationMapper conversationMapper,
                                  ConversationMessageMapper messageMapper,
                                  MessageAttachmentMapper attachmentMapper,
                                  EmotionAnalysisService analysisService) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.attachmentMapper = attachmentMapper;
        this.analysisService = analysisService;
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
