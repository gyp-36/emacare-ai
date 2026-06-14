package com.emocare.ai.controller;

import com.emocare.ai.chain.EmotionContext;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.security.CurrentUser;
import com.emocare.ai.service.EmotionService;
import com.emocare.ai.template.TextComfortGenerator;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 情绪分析控制器
 */
@RestController
@RequestMapping("/api/emotion")
public class EmotionController {

    private final EmotionService emotionService;
    private final TextComfortGenerator comfortGenerator;

    public EmotionController(EmotionService emotionService,
                             TextComfortGenerator comfortGenerator) {
        this.emotionService = emotionService;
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
}