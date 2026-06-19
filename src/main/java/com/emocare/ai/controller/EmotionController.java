package com.emocare.ai.controller;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.entity.EmotionRecord;
import com.emocare.ai.mapper.EmotionRecordMapper;
import com.emocare.ai.security.CurrentUser;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.template.TextComfortGenerator;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 情绪分析控制器
 */
@RestController
@RequestMapping("/api/emotion")
public class EmotionController {

    private final EmotionService emotionService;
    private final EmotionRecordMapper recordMapper;
    private final TextComfortGenerator comfortGenerator;

    public EmotionController(EmotionService emotionService,
                             EmotionRecordMapper recordMapper,
                             TextComfortGenerator comfortGenerator) {
        this.emotionService = emotionService;
        this.recordMapper = recordMapper;
        this.comfortGenerator = comfortGenerator;
    }

    @PostMapping("/text")
    public Result<Map<String, Object>> analyzeText(@RequestBody Map<String, Object> request,
                                                    @CurrentUser Long userId) {
        String textContent = (String) request.get("textContent");
        EmotionContext result = emotionService.analyzeText(userId, textContent);

        Map<String, Object> data = new HashMap<>();
        data.put("fusedEmotion", result.getFusedEmotion());
        data.put("riskLevel", result.getRiskLevel());
        data.put("riskScore", result.getRiskScore());
        data.put("comfortText", comfortGenerator.getComfortText());
        data.put("relaxationPlan", comfortGenerator.getRelaxationPlan());
        data.put("advice", comfortGenerator.getAdvice());

        return Result.success(data);
    }

    @PostMapping("/fuse")
    public Result<Map<String, Object>> fuse(@RequestBody Map<String, Object> request,
                                             @CurrentUser Long userId) {
        String textContent = (String) request.get("textContent");
        EmotionContext result = emotionService.fuseAnalyze(userId, textContent, null, null);

        Map<String, Object> data = new HashMap<>();
        data.put("fusedEmotion", result.getFusedEmotion());
        data.put("riskLevel", result.getRiskLevel());
        data.put("riskScore", result.getRiskScore());
        data.put("comfortText", comfortGenerator.getComfortText());
        data.put("relaxationPlan", comfortGenerator.getRelaxationPlan());
        data.put("advice", comfortGenerator.getAdvice());

        return Result.success(data);
    }

    @GetMapping("/history")
    public Result<List<EmotionRecord>> getHistory(@CurrentUser Long userId,
                                                   @RequestParam(required = false) Integer page,
                                                   @RequestParam(required = false) Integer size) {
        QueryWrapper<EmotionRecord> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId)
                    .orderByDesc("create_time");

        int pageNum = page != null ? page : 1;
        int pageSize = size != null ? size : 10;

        List<EmotionRecord> records = recordMapper.selectList(queryWrapper);
        int start = (pageNum - 1) * pageSize;
        int end = Math.min(start + pageSize, records.size());
        List<EmotionRecord> pagedRecords = records.subList(start, Math.min(start, records.size()) < records.size() ? end : start);

        Map<String, Object> data = new HashMap<>();
        data.put("records", pagedRecords);
        data.put("total", records.size());
        data.put("page", pageNum);
        data.put("size", pageSize);

        return Result.success(data);
    }
}