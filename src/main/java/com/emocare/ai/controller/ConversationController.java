package com.emocare.ai.controller;

import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.*;
import com.emocare.ai.entity.Conversation;
import com.emocare.ai.entity.ConversationMessage;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.ConversationService;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 对话控制器
 */
@RestController
@RequestMapping("/api/conversation")
public class ConversationController {

    private final ConversationService conversationService;

    public ConversationController(ConversationService conversationService) {
        this.conversationService = conversationService;
    }

    /**
     * 创建新对话
     */
    @PostMapping
    public Result<ConversationVO> createConversation(@RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        String title = (String) request.get("title");
        Conversation conversation = conversationService.createConversation(userId, title);
        return Result.success(toConversationVO(conversation));
    }

    /**
     * 获取对话列表（分页）
     */
    @GetMapping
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
     * 更新对话状态
     */
    @PutMapping("/{id}")
    public Result<ConversationVO> updateConversationStatus(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Integer status = (Integer) request.get("status");
        Conversation conversation = conversationService.updateConversationStatus(id, userId, status);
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
     * 发送消息
     */
    @PostMapping("/{id}/message")
    public Result<ConversationMessageVO> sendMessage(
            @PathVariable Long id,
            @RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Integer role = (Integer) request.get("role");
        Integer contentType = (Integer) request.get("contentType");
        String textContent = (String) request.get("textContent");
        String emotionType = (String) request.get("emotionType");
        Double emotionConfidence = request.get("emotionConfidence") != null
            ? Double.parseDouble(request.get("emotionConfidence").toString()) : null;
        Integer riskLevel = (Integer) request.get("riskLevel");

        ConversationMessage message = conversationService.sendMessage(
                id, userId, role, contentType, textContent,
                emotionType, emotionConfidence, riskLevel);

        if (message == null) {
            return Result.error("对话不存在");
        }
        return Result.success(toConversationMessageVO(message));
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

        List<ConversationMessageVO> voList = messagePage.getRecords().stream()
            .map(this::toConversationMessageVO)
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
            @RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        Integer fileType = (Integer) request.get("fileType");
        String fileUrl = (String) request.get("fileUrl");
        String fileName = (String) request.get("fileName");
        Long fileSize = request.get("fileSize") != null
            ? Long.parseLong(request.get("fileSize").toString()) : null;
        Integer duration = (Integer) request.get("duration");

        MessageAttachment attachment = conversationService.addAttachment(
                messageId, userId, fileType, fileUrl, fileName, fileSize, duration);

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
        if (entity == null) return null;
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
            .build();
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
