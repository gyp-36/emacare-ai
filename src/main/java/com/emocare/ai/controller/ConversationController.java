package com.emocare.ai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.dto.request.BatchDeleteMessagesRequest;
import com.emocare.ai.dto.request.ConversationUpdateRequest;
import com.emocare.ai.dto.request.CreateConversationRequest;
import com.emocare.ai.dto.request.MessageAttachmentRequest;
import com.emocare.ai.dto.request.SendMessageRequest;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.*;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.enums.FileType;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.ConversationService;
import jakarta.validation.Valid;
import org.springframework.http.MediaType;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.method.annotation.SseEmitter;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * 对话控制器
 */
@RestController
@RequestMapping("/conversation")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /**
     * 创建新对话
     */
    @PostMapping("/create")
    public Result<ConversationVO> createConversation(@RequestBody CreateConversationRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Conversation conversation = conversationService.createConversation(userId, request.getTitle());
        return Result.success(toConversationVO(conversation));
    }

    /**
     * 获取对话列表（分页）
     */
    @GetMapping("/list")
    public Result<PageVO<ConversationVO>> getConversationList(
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "10") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<Conversation> conversationPage = conversationService.getConversationList(userId, page, size);

        List<ConversationVO> voList = conversationPage.getRecords().stream()
            .map(this::toConversationVO)
            .collect(Collectors.toList());

        PageVO<ConversationVO> pageVO = PageVO.of(
            conversationPage.getCurrent(),
            conversationPage.getSize(),
            conversationPage.getTotal(),
            voList
        );

        return Result.pageVO(pageVO);
    }

    /**
     * 获取对话详情
     */
    @GetMapping("/{id}")
    public Result<ConversationVO> getConversation(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        Conversation conversation = conversationService.getConversation(id, userId);
        if (conversation == null) {
            return Result.error("对话不存在");
        }
        return Result.success(toConversationVO(conversation));
    }

    /**
     * 更新对话
     */
    @PutMapping("/{id}")
    public Result<ConversationVO> updateConversation(
            @PathVariable Long id,
            @RequestBody ConversationUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Conversation conversation = conversationService.updateConversation(id, userId, request.getTitle(), request.getStatus());
        if (conversation == null) {
            return Result.error("对话不存在");
        }
        return Result.success(toConversationVO(conversation));
    }

    /**
     * 删除对话
     */
    @DeleteMapping("/{id}")
    public Result<Void> deleteConversation(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean success = conversationService.deleteConversation(id, userId);
        if (!success) {
            return Result.error("对话不存在");
        }
        return Result.success(null);
    }

    /**
     * 发送消息（同步方式，废弃，请使用 /{id}/message/stream）
     * 支持自动情绪分析：如果前端未传入分析结果，后端自动进行智能混合分析
     * @deprecated 已废弃，请迁移到流式接口 POST /{id}/message/stream
     */
    @Deprecated
    @PostMapping("/{id}/message")
    public Result<ConversationMessageVO> sendMessage(
            @PathVariable Long id,
            @RequestBody SendMessageRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        ConversationMessage message = conversationService.sendMessage(
                id, userId, request.getRole(), request.getContentType(), request.getTextContent(),
                request.getEmotionType(), request.getEmotionConfidence(), request.getRiskLevel());

        if (message == null) {
            return Result.error("对话不存在");
        }
        return Result.success(toConversationMessageVO(message));
    }

    /**
     * 流式发送消息（SSE，三模态统一）
     * contentType: 1=文本 2=语音 3=表情
     * 事件序列: start → chunk(s) → emotion → risk → done | error
     */
    @PostMapping(value = "/{id}/message/stream", produces = MediaType.TEXT_EVENT_STREAM_VALUE)
    public SseEmitter streamMessage(
            @PathVariable Long id,
            @RequestBody SendMessageRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        return conversationService.streamMessage(id, request, userId);
    }

    /**
     * 获取消息列表
     */
    @GetMapping("/{id}/message")
    public Result<PageVO<ConversationMessageVO>> getMessageList(
            @PathVariable Long id,
            @RequestParam(required = false, defaultValue = "1") int page,
            @RequestParam(required = false, defaultValue = "50") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        Page<ConversationMessage> messagePage = conversationService.getMessageList(id, userId, page, size);

        // 批量获取消息附件
        List<Long> messageIds = messagePage.getRecords().stream()
            .map(ConversationMessage::getId)
            .collect(Collectors.toList());
        Map<Long, List<MessageAttachment>> attachmentMap =
            conversationService.getAttachmentMapByMessageIds(messageIds);

        List<ConversationMessageVO> voList = messagePage.getRecords().stream()
            .map(msg -> toConversationMessageVO(msg, attachmentMap.get(msg.getId())))
            .collect(Collectors.toList());

        PageVO<ConversationMessageVO> pageVO = PageVO.of(
            messagePage.getCurrent(),
            messagePage.getSize(),
            messagePage.getTotal(),
            voList
        );

        return Result.pageVO(pageVO);
    }

    /**
     * 添加消息附件
     */
    @PostMapping("/message/{messageId}/attachment")
    public Result<MessageAttachmentVO> addAttachment(
            @PathVariable Long messageId,
            @RequestBody MessageAttachmentRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        MessageAttachment attachment = conversationService.addAttachment(
                messageId, userId, request.getFileType(), request.getFileUrl(),
                request.getFileName(), request.getFileSize(), request.getDuration());

        return Result.success(toMessageAttachmentVO(attachment));
    }

    /**
     * 获取消息附件列表
     */
    @GetMapping("/message/{messageId}/attachment")
    public Result<List<MessageAttachmentVO>> getAttachmentList(@PathVariable Long messageId) {
        List<MessageAttachment> attachments = conversationService.getAttachmentList(messageId);
        List<MessageAttachmentVO> voList = attachments.stream()
            .map(this::toMessageAttachmentVO)
            .collect(Collectors.toList());
        return Result.success(voList);
    }

    /**
     * 删除单条消息（软删除）
     */
    @DeleteMapping("/{id}/message/{messageId}")
    public Result<Void> deleteMessage(
            @PathVariable Long id,
            @PathVariable Long messageId) {
        Long userId = SecurityUtils.getCurrentUserId();
        boolean success = conversationService.deleteMessage(id, messageId, userId);
        if (!success) {
            return Result.error("消息不存在或无权操作");
        }
        return Result.success(null);
    }

    /**
     * 批量删除消息
     */
    @PostMapping("/{id}/message/batch-delete")
    public Result<Integer> batchDeleteMessages(
            @PathVariable Long id,
            @Valid @RequestBody BatchDeleteMessagesRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        int count = conversationService.batchDeleteMessages(id, request.getIds(), userId);
        return Result.success(count);
    }

    /**
     * 自动生成对话标题（基于首条用户消息）
     */
    @PostMapping("/{id}/generate-title")
    public Result<String> generateConversationTitle(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        String title = conversationService.generateConversationTitle(id, userId);
        if (title == null) {
            return Result.error("无法生成标题");
        }
        return Result.success(title);
    }

    // ==================== 实体转 VO ====================

    private ConversationVO toConversationVO(Conversation entity) {
        if (entity == null) return null;
        return ConversationVO.builder()
            .id(entity.getId())
            .userId(entity.getUserId())
            .title(entity.getTitle())
            .status(entity.getStatus())
            .emotionType(entity.getEmotionType())
            .riskLevel(entity.getRiskLevel() != null ? RiskLevel.fromCode(entity.getRiskLevel()) : null)
            .messageCount(entity.getMessageCount())
            .lastMessageTime(entity.getLastMessageTime())
            .createTime(entity.getCreateTime())
            .build();
    }

    private ConversationMessageVO toConversationMessageVO(ConversationMessage entity) {
        return toConversationMessageVO(entity, null);
    }

    private ConversationMessageVO toConversationMessageVO(ConversationMessage entity, List<MessageAttachment> attachments) {
        if (entity == null) return null;
        Map<String, Object> attachmentsMap = buildAttachmentsMap(attachments);
        return ConversationMessageVO.builder()
            .id(entity.getId())
            .conversationId(entity.getConversationId())
            .userId(entity.getUserId())
            .role(entity.getRole())
            .contentType(entity.getContentType())
            .textContent(entity.getTextContent())
            .emotionType(entity.getEmotionType())
            .emotionConfidence(entity.getEmotionConfidence())
            .riskLevel(entity.getRiskLevel() != null ? RiskLevel.fromCode(entity.getRiskLevel()) : null)
            .analysisSource(entity.getAnalysisSource())
            .createTime(entity.getCreateTime())
            .attachments(attachmentsMap.isEmpty() ? null : attachmentsMap)
            .build();
    }

    /**
     * 将附件列表转换为前端期望的格式
     * 格式: { images: ["url1", "url2"], audio: "url" }
     */
    private Map<String, Object> buildAttachmentsMap(List<MessageAttachment> attachments) {
        if (attachments == null || attachments.isEmpty()) {
            return Collections.emptyMap();
        }
        List<String> images = new ArrayList<>();
        String audio = null;
        for (MessageAttachment att : attachments) {
            if (att.getFileType() == null) continue;
            FileType fileType = FileType.fromCode(att.getFileType());
            switch (fileType) {
                case IMAGE -> images.add(att.getFileUrl());
                case VOICE -> audio = att.getFileUrl();
                case DOCUMENT -> { /* 暂不支持，忽略 */ }
            }
        }
        Map<String, Object> map = new HashMap<>();
        if (!images.isEmpty()) {
            map.put("images", images);
        }
        if (audio != null) {
            map.put("audio", audio);
        }
        return map;
    }

    private MessageAttachmentVO toMessageAttachmentVO(MessageAttachment entity) {
        if (entity == null) return null;
        return MessageAttachmentVO.builder()
            .id(entity.getId())
            .messageId(entity.getMessageId())
            .userId(entity.getUserId())
            .fileType(entity.getFileType())
            .fileUrl(entity.getFileUrl())
            .fileName(entity.getFileName())
            .fileSize(entity.getFileSize())
            .duration(entity.getDuration())
            .createTime(entity.getCreateTime())
            .build();
    }
}
