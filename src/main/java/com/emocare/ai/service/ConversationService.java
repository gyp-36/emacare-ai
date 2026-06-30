package com.emocare.ai.service;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.dto.request.SendMessageRequest;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.List;

/**
 * 对话服务接口
 */
public interface ConversationService {

    /**
     * 创建新对话
     */
    Conversation createConversation(Long userId, String title);

    /**
     * 获取用户对话列表（分页）
     */
    Page<Conversation> getConversationList(Long userId, int pageNum, int pageSize);

    /**
     * 获取对话详情
     */
    Conversation getConversation(Long conversationId, Long userId);

    /**
     * 更新对话（标题、状态）
     */
    Conversation updateConversation(Long conversationId, Long userId, String title, Integer status);

    /**
     * 删除对话（软删除）
     */
    boolean deleteConversation(Long conversationId, Long userId);

    /**
     * 发送消息（同步入口，废弃，请使用 streamMessage）
     * @deprecated 已废弃，请迁移到流式接口 streamMessage
     */
    @Deprecated
    ConversationMessage sendMessage(Long conversationId, Long userId, Integer role,
                                   Integer contentType, String textContent,
                                   String emotionType, Double emotionConfidence, Integer riskLevel);

    /**
     * 流式发送消息（SSE，三模态统一）
     */
    SseEmitter streamMessage(Long conversationId, SendMessageRequest request, Long userId);

    /**
     * 获取对话消息列表
     */
    Page<ConversationMessage> getMessageList(Long conversationId, Long userId, int pageNum, int pageSize);

    /**
     * 添加消息附件
     */
    MessageAttachment addAttachment(Long messageId, Long userId, Integer fileType,
                                   String fileUrl, String fileName, Long fileSize, Integer duration);

    /**
     * 获取消息附件列表
     */
    java.util.List<MessageAttachment> getAttachmentList(Long messageId);

    /**
     * 批量获取消息附件（根据消息ID列表）
     */
    java.util.Map<Long, java.util.List<MessageAttachment>> getAttachmentMapByMessageIds(java.util.List<Long> messageIds);

    /**
     * 删除单条消息（软删除）
     */
    boolean deleteMessage(Long conversationId, Long messageId, Long userId);

    /**
     * 批量删除消息（软删除）
     */
    int batchDeleteMessages(Long conversationId, List<Long> messageIds, Long userId);

    /**
     * 根据用户首条消息生成对话标题
     *
     * @param conversationId 对话 ID
     * @param userId         用户 ID
     * @return 生成的标题，若对话不存在或无法生成返回 null
     */
    String generateConversationTitle(Long conversationId, Long userId);
}
