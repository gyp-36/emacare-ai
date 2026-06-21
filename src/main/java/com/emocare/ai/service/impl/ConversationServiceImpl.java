package com.emocare.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.mapper.ConversationMapper;
import com.emocare.ai.mapper.ConversationMessageMapper;
import com.emocare.ai.mapper.MessageAttachmentMapper;
import com.emocare.ai.service.ConversationService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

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

    public ConversationServiceImpl(ConversationMapper conversationMapper,
                                  ConversationMessageMapper messageMapper,
                                  MessageAttachmentMapper attachmentMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.attachmentMapper = attachmentMapper;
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
    public Conversation updateConversationStatus(Long conversationId, Long userId, Integer status) {
        Conversation conversation = getConversation(conversationId, userId);
        if (conversation == null) {
            return null;
        }
        conversation.setStatus(status);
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

        conversation.setIsDeleted(1);
        conversation.setUpdateTime(LocalDateTime.now());
        conversationMapper.updateById(conversation);

        QueryWrapper<ConversationMessage> msgWrapper = new QueryWrapper<>();
        msgWrapper.eq("conversation_id", conversationId)
                  .eq("user_id", userId);
        List<ConversationMessage> messages = messageMapper.selectList(msgWrapper);
        for (ConversationMessage msg : messages) {
            msg.setIsDeleted(1);
            messageMapper.updateById(msg);

            QueryWrapper<MessageAttachment> attWrapper = new QueryWrapper<>();
            attWrapper.eq("message_id", msg.getId());
            List<MessageAttachment> attachments = attachmentMapper.selectList(attWrapper);
            for (MessageAttachment att : attachments) {
                att.setIsDeleted(1);
                attachmentMapper.updateById(att);
            }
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

        ConversationMessage message = new ConversationMessage();
        message.setConversationId(conversationId);
        message.setUserId(userId);
        message.setRole(role);
        message.setContentType(contentType);
        message.setTextContent(textContent);
        message.setEmotionType(emotionType);
        message.setEmotionConfidence(emotionConfidence != null ? new java.math.BigDecimal(emotionConfidence.toString()) : null);
        message.setRiskLevel(riskLevel);
        message.setCreateTime(LocalDateTime.now());
        messageMapper.insert(message);

        conversation.setMessageCount(conversation.getMessageCount() + 1);
        conversation.setLastMessageTime(LocalDateTime.now());
        if (emotionType != null) {
            conversation.setEmotionType(emotionType);
        }
        if (riskLevel != null) {
            conversation.setRiskLevel(riskLevel);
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
