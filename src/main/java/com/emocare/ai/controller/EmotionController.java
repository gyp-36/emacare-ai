package com.emocare.ai.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.dto.request.EmotionAnalysisRequest;
import com.emocare.ai.dto.response.EmotionAnalysisResponse;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.*;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.enums.RiskLevel;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.EmotionAnalysisService;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.service.SessionSummaryService;
import com.emocare.ai.template.TextComfortGenerator;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 情绪分析控制器
 */
@RestController
@RequestMapping("/api/emotion")
public class EmotionController {

    private final EmotionService emotionService;
    private final EmotionRecordMapper recordMapper;
    private final TextComfortGenerator comfortGenerator;
    private final EmotionAnalysisService analysisService;
    private final SessionSummaryService sessionSummaryService;

    public EmotionController(EmotionService emotionService,
                             EmotionRecordMapper recordMapper,
                             TextComfortGenerator comfortGenerator,
                             EmotionAnalysisService analysisService,
                             SessionSummaryService sessionSummaryService) {
        this.emotionService = emotionService;
        this.recordMapper = recordMapper;
        this.comfortGenerator = comfortGenerator;
        this.analysisService = analysisService;
        this.sessionSummaryService = sessionSummaryService;
    }

    /**
     * 智能混合分析（知识库优先 + AI 兜底）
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
            .analysisSource(context.getAnalysisSource())
            .emotion(context.getFusedEmotion())
            .confidence(context.getTextResult() != null ?
                context.getTextResult().getConfidence() : 0)
            .riskLevel(context.getRiskLevel())
            .riskScore(context.getRiskScore())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .knowledgeTitle(context.getMatchedKnowledge() != null ?
                context.getMatchedKnowledge().getTitle() : null)
            .knowledgeContent(context.getMatchedKnowledge() != null ?
                context.getMatchedKnowledge().getContent() : null)
            .build();

        return Result.success(response);
    }

    @PostMapping("/text")
    public Result<TextAnalysisVO> analyzeText(@RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        String textContent = (String) request.get("textContent");
        EmotionContext result = emotionService.analyzeText(userId, textContent);

        TextAnalysisVO vo = TextAnalysisVO.builder()
            .fusedEmotion(result.getFusedEmotion())
            .riskLevel(result.getRiskLevel())
            .riskScore(result.getRiskScore())
            .comfortText(comfortGenerator.getComfortText())
            .relaxationPlan(comfortGenerator.getRelaxationPlan())
            .advice(comfortGenerator.getAdvice())
            .build();

        return Result.success(vo);
    }

    @PostMapping("/fuse")
    public Result<FuseAnalysisVO> fuse(@RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();
        String textContent = (String) request.get("textContent");
        EmotionContext result = emotionService.fuseAnalyze(userId, textContent, null, null);

        FuseAnalysisVO vo = FuseAnalysisVO.builder()
            .fusedEmotion(result.getFusedEmotion())
            .riskLevel(result.getRiskLevel())
            .riskScore(result.getRiskScore())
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
    public Result<ManualAnalyzeVO> manualAnalyze(@RequestBody java.util.Map<String, Object> request) {
        Long userId = SecurityUtils.getCurrentUserId();

        String startTimeStr = (String) request.get("startTime");
        String endTimeStr = (String) request.get("endTime");

        java.time.LocalDateTime startTime = java.time.LocalDateTime.parse(startTimeStr);
        java.time.LocalDateTime endTime = java.time.LocalDateTime.parse(endTimeStr);

        var report = sessionSummaryService.generateCustomSummary(userId, startTime, endTime);

        ManualAnalyzeVO vo = null;
        if (report != null) {
            vo = ManualAnalyzeVO.builder()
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
