package com.emocare.ai.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.dto.request.EmotionAnalysisRequest;
import com.emocare.ai.dto.request.ManualAnalyzeRequest;
import com.emocare.ai.dto.request.TextAnalysisRequest;
import com.emocare.ai.dto.response.EmotionAnalysisResponse;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.*;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.entity.MessageAttachment;
import com.emocare.ai.enums.FileType;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.mapper.MessageAttachmentMapper;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.service.MinIOService;
import com.emocare.ai.service.SessionSummaryService;
import com.emocare.ai.template.TextComfortGenerator;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 情绪分析控制器
 */
@RestController
@RequestMapping("/emotion")
public class EmotionController {

    private final EmotionService emotionService;
    private final EmotionRecordMapper recordMapper;
    private final TextComfortGenerator comfortGenerator;
    private final EmotionAnalysisService analysisService;
    private final SessionSummaryService sessionSummaryService;
    private final MinIOService minIOService;
    private final MessageAttachmentMapper attachmentMapper;

    public EmotionController(EmotionService emotionService,
                             EmotionRecordMapper recordMapper,
                             TextComfortGenerator comfortGenerator,
                             EmotionAnalysisService analysisService,
                             SessionSummaryService sessionSummaryService,
                             MinIOService minIOService,
                             MessageAttachmentMapper attachmentMapper) {
        this.emotionService = emotionService;
        this.recordMapper = recordMapper;
        this.comfortGenerator = comfortGenerator;
        this.analysisService = analysisService;
        this.sessionSummaryService = sessionSummaryService;
        this.minIOService = minIOService;
        this.attachmentMapper = attachmentMapper;
    }

    /**
     * 上传表情图片
     * 返回附件ID和URL，前端调用发送接口时传入attachmentId
     */
    @PostMapping("/upload-face")
    public Result<MessageAttachmentVO> uploadFaceImage(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long conversationId) {
        Long userId = SecurityUtils.getCurrentUserId();

        try {
            // 上传到 MinIO（按类型分子目录）
            String fileUrl = minIOService.uploadFile(
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType(),
                    file.getOriginalFilename(),
                    "image",
                    userId,
                    conversationId
            );

            // 保存附件记录（messageId 暂时为 null，发送时更新）
            MessageAttachment attachment = new MessageAttachment();
            attachment.setUserId(userId);
            attachment.setFileType(FileType.IMAGE.getCode());
            attachment.setFileUrl(fileUrl);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileSize(file.getSize());
            attachment.setCreateTime(java.time.LocalDateTime.now());
            attachmentMapper.insert(attachment);

            MessageAttachmentVO vo = MessageAttachmentVO.builder()
                    .id(attachment.getId())
                    .messageId(null)
                    .userId(userId)
                    .fileType(FileType.IMAGE.getCode())
                    .fileUrl(fileUrl)
                    .fileName(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .build();

            return Result.success(vo);
        } catch (Exception e) {
            return Result.error("图片上传失败: " + e.getMessage());
        }
    }

    /**
     * 上传语音音频
     * 返回附件ID和URL，前端调用发送接口时传入attachmentId
     */
    @PostMapping("/upload-voice")
    public Result<MessageAttachmentVO> uploadVoiceAudio(
            @RequestParam("file") MultipartFile file,
            @RequestParam Long conversationId) {
        Long userId = SecurityUtils.getCurrentUserId();

        try {
            // 上传到 MinIO（按类型分子目录）
            String fileUrl = minIOService.uploadFile(
                    file.getInputStream(),
                    file.getSize(),
                    file.getContentType(),
                    file.getOriginalFilename(),
                    "voice",
                    userId,
                    conversationId
            );

            // 保存附件记录（messageId 暂时为 null，发送时更新）
            MessageAttachment attachment = new MessageAttachment();
            attachment.setUserId(userId);
            attachment.setFileType(FileType.VOICE.getCode());
            attachment.setFileUrl(fileUrl);
            attachment.setFileName(file.getOriginalFilename());
            attachment.setFileSize(file.getSize());
            attachment.setCreateTime(java.time.LocalDateTime.now());
            attachmentMapper.insert(attachment);

            MessageAttachmentVO vo = MessageAttachmentVO.builder()
                    .id(attachment.getId())
                    .messageId(null)
                    .userId(userId)
                    .fileType(FileType.VOICE.getCode())
                    .fileUrl(fileUrl)
                    .fileName(file.getOriginalFilename())
                    .fileSize(file.getSize())
                    .build();

            return Result.success(vo);
        } catch (Exception e) {
            return Result.error("音频上传失败: " + e.getMessage());
        }
    }

    /**
     * 智能混合分析（AI 分析）
     */
    @PostMapping("/analyze")
    public Result<EmotionAnalysisResponse> analyze(@RequestBody EmotionAnalysisRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        // 解析二进制数据
        byte[] voiceData = null;
        byte[] faceData = null;
        if (request.getVoice() != null) {
            voiceData = java.util.Base64.getDecoder().decode(request.getVoice());
        }
        if (request.getFace() != null) {
            faceData = java.util.Base64.getDecoder().decode(request.getFace());
        }

        // 执行智能混合分析
        EmotionContext context = analysisService.analyze(
            userId,
            request.getConversationId(),
            request.getText(),
            voiceData,
            faceData
        );

        // 构建响应
        EmotionAnalysisResponse response = EmotionAnalysisResponse.builder()
            .recordId(context.getRecordId())
            .emotion(context.getFusedEmotion())
            .confidence(context.getTextResult() != null ?
                context.getTextResult().getConfidence() : 0)
            .riskLevel(context.getRiskLevel())
            .riskScore(context.getRiskScore())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .build();

        return Result.success(response);
    }

    @PostMapping("/text")
    public Result<TextAnalysisVO> analyzeText(@RequestBody TextAnalysisRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        EmotionContext result = emotionService.analyzeText(userId, request.getTextContent());

        TextAnalysisVO vo = TextAnalysisVO.builder()
            .fusedEmotion(result.getFusedEmotion())
            .riskLevel(result.getRiskLevel())
            .riskScore(result.getRiskScore())
            .attentionPoints(result.getAttentionPoints())
            .trendKeywords(result.getTrendKeywords())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .build();

        return Result.success(vo);
    }

    @PostMapping("/fuse")
    public Result<FuseAnalysisVO> fuse(@RequestBody TextAnalysisRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        EmotionContext result = emotionService.fuseAnalyze(userId, request.getTextContent(), null, null);

        FuseAnalysisVO vo = FuseAnalysisVO.builder()
            .fusedEmotion(result.getFusedEmotion())
            .riskLevel(result.getRiskLevel())
            .riskScore(result.getRiskScore())
            .attentionPoints(result.getAttentionPoints())
            .trendKeywords(result.getTrendKeywords())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .build();

        return Result.success(vo);
    }

    @GetMapping("/history")
    public Result<PageVO<EmotionRecordVO>> getHistory(@RequestParam(required = false) Integer page,
                                                      @RequestParam(required = false) Integer size) {
        Long userId = SecurityUtils.getCurrentUserId();
        QueryWrapper<EmotionRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .orderByDesc("create_time");

        int pageNum = page != null ? page : 1;
        int pageSize = size != null ? size : 10;

        // 使用 MyBatis-Plus 分页
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<EmotionRecord> pageParam =
            new com.baomidou.mybatisplus.extension.plugins.pagination.Page<>(pageNum, pageSize);
        com.baomidou.mybatisplus.extension.plugins.pagination.Page<EmotionRecord> recordPage =
            recordMapper.selectPage(pageParam, queryWrapper);

        List<EmotionRecordVO> voList = recordPage.getRecords().stream()
            .map(this::toEmotionRecordVO)
            .collect(Collectors.toList());

        PageVO<EmotionRecordVO> pageVO = PageVO.of(
            recordPage.getCurrent(),
            recordPage.getSize(),
            recordPage.getTotal(),
            voList
        );

        return Result.pageVO(pageVO);
    }

    /**
     * 获取会话情绪统计
     */
    @GetMapping("/session/{conversationId}/stats")
    public Result<SessionSummaryService.EmotionStats> getSessionStats(@PathVariable Long conversationId) {
        SessionSummaryService.EmotionStats stats = sessionSummaryService.getSessionEmotionStats(conversationId);
        return Result.success(stats);
    }

    /**
     * 获取会话汇总
     */
    @GetMapping("/session/{conversationId}/summary")
    public Result<SessionSummaryVO> getSessionSummary(@PathVariable Long conversationId) {
        var report = sessionSummaryService.generateSessionSummary(conversationId);

        SessionSummaryVO vo = null;
        if (report != null) {
            vo = SessionSummaryVO.builder()
                .reportId(report.getId())
                .emotionSummary(report.getEmotionSummary())
                .trendAnalysis(report.getTrendAnalysis())
                .advice(report.getAdvice())
                .periodStart(report.getPeriodStart())
                .periodEnd(report.getPeriodEnd())
                .build();
        }

        return Result.success(vo);
    }

    /**
     * 手动触发时间段分析
     */
    @PostMapping("/manual-analyze")
    public Result<Boolean> manualAnalyze(@RequestBody ManualAnalyzeRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();

        var report = sessionSummaryService.generateCustomSummary(
            userId, request.getConversationId(), request.getStartTime(), request.getEndTime());

        if (report == null) {
            return Result.success(false);
        }

        return Result.success(true);
    }

    /**
     * 对会话进行深度分析（用户+AI 的所有消息）
     */
    @PostMapping("/conversation-analyze")
    public Result<ConversationAnalysisVO> analyzeConversation(
            @RequestParam Long conversationId,
            @RequestParam(required = false) java.time.LocalDateTime startTime,
            @RequestParam(required = false) java.time.LocalDateTime endTime) {
        Long userId = SecurityUtils.getCurrentUserId();

        EmotionContext result = emotionService.analyzeConversation(
            userId, conversationId, startTime, endTime);

        if (result == null) {
            return Result.error("没有可分析的消息或会话不存在");
        }

        ConversationAnalysisVO vo = ConversationAnalysisVO.builder()
            .conversationId(conversationId)
            .fusedEmotion(result.getFusedEmotion())
            .riskLevel(result.getRiskLevel())
            .riskScore(result.getRiskScore())
            .attentionPoints(result.getAttentionPoints())
            .trendKeywords(result.getTrendKeywords())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .build();

        return Result.success(vo);
    }

    /**
     * 实体转 VO
     */
    private EmotionRecordVO toEmotionRecordVO(EmotionRecord entity) {
        return EmotionRecordVO.builder()
            .id(entity.getId())
            .userId(entity.getUserId())
            .inputType(entity.getInputType())
            .inputContent(entity.getInputContent())
            .textEmotion(entity.getTextEmotion())
            .textConfidence(entity.getTextConfidence())
            .voiceEmotion(entity.getVoiceEmotion())
            .voiceConfidence(entity.getVoiceConfidence())
            .faceEmotion(entity.getFaceEmotion())
            .faceConfidence(entity.getFaceConfidence())
            .fusedEmotion(entity.getFusedEmotion())
            .riskLevel(entity.getRiskLevel() != null ? RiskLevel.fromCode(entity.getRiskLevel()) : null)
            .riskScore(entity.getRiskScore())
            .createTime(entity.getCreateTime())
            .build();
    }
}
