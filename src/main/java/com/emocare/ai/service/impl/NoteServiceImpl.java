package com.emocare.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.entity.UserNote;
import com.emocare.ai.mapper.UserNoteMapper;
import com.emocare.ai.prompt.NotePromptProvider;
import com.emocare.ai.service.NoteService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * 用户笔记服务实现
 */
@Slf4j
@Service
public class NoteServiceImpl implements NoteService {

    @Autowired
    private UserNoteMapper noteMapper;

    @Autowired
    private DeepSeekAdapter deepSeekAdapter;

    @Autowired
    private NotePromptProvider notePromptProvider;

    @Override
    public UserNote createNote(Long userId, String title, String content) {
        UserNote note = new UserNote();
        note.setUserId(userId);
        note.setTitle(title);
        note.setContent(content);
        noteMapper.insert(note);
        return note;
    }

    @Override
    public IPage<UserNote> getUserNotes(Long userId, int page, int size) {
        Page<UserNote> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserNote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNote::getUserId, userId)
               .eq(UserNote::getIsDeleted, 0)
               .orderByDesc(UserNote::getCreateTime);
        return noteMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public IPage<UserNote> searchUserNotesByTitle(Long userId, String keyword, int page, int size) {
        Page<UserNote> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<UserNote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNote::getUserId, userId)
               .eq(UserNote::getIsDeleted, 0);
        if (keyword != null && !keyword.trim().isEmpty()) {
            wrapper.like(UserNote::getTitle, keyword.trim());
        }
        wrapper.orderByDesc(UserNote::getCreateTime);
        return noteMapper.selectPage(pageParam, wrapper);
    }

    @Override
    public UserNote getNoteById(Long userId, Long noteId) {
        LambdaQueryWrapper<UserNote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNote::getId, noteId)
               .eq(UserNote::getUserId, userId)
               .eq(UserNote::getIsDeleted, 0);
        return noteMapper.selectOne(wrapper);
    }

    @Override
    public void deleteNote(Long userId, Long noteId) {
        LambdaQueryWrapper<UserNote> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(UserNote::getId, noteId)
               .eq(UserNote::getUserId, userId);
        noteMapper.delete(wrapper);
    }

    @Override
    public UserNote updateNote(Long userId, Long noteId, String title, String content) {
        UserNote note = getNoteById(userId, noteId);
        if (note == null) {
            return null;
        }
        note.setTitle(title);
        note.setContent(content);
        noteMapper.updateById(note);
        return note;
    }

    @Override
    public UserNote analyzeNote(Long userId, Long noteId) {
        UserNote note = getNoteById(userId, noteId);
        if (note == null) {
            return null;
        }

        String prompt = notePromptProvider.buildAnalysisPrompt(note.getContent());
        String aiResponse = deepSeekAdapter.generateText(prompt);

        parseAndSetAnalysisResult(note, aiResponse);

        noteMapper.updateById(note);
        return note;
    }

    private void parseAndSetAnalysisResult(UserNote note, String aiResponse) {
        Pattern pattern = Pattern.compile("【情绪:(.+?),\\s*置信度:([\\d.]+)】");
        Matcher matcher = pattern.matcher(aiResponse);

        String analysisResult = aiResponse;
        String emotionType = "平静";
        BigDecimal confidence = BigDecimal.valueOf(0.5);

        if (matcher.find()) {
            emotionType = matcher.group(1).trim();
            confidence = new BigDecimal(matcher.group(2).trim());
            analysisResult = aiResponse.substring(0, matcher.start()).trim();
        } else {
            log.warn("AI响应中未找到情绪标签格式: {}", aiResponse);
        }

        note.setEmotionType(emotionType);
        note.setEmotionConfidence(confidence);
        note.setRiskLevel(determineRiskLevel(confidence.doubleValue()));
        note.setAnalysisResult(analysisResult);
    }

    private Integer determineRiskLevel(double confidence) {
        if (confidence > 0.7) {
            return 1; // 低风险
        } else if (confidence >= 0.4) {
            return 2; // 中风险
        } else {
            return 3; // 高风险
        }
    }
}
