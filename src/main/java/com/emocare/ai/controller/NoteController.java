package com.emocare.ai.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emocare.ai.dto.request.NoteCreateRequest;
import com.emocare.ai.dto.request.NoteSearchRequest;
import com.emocare.ai.dto.request.NoteUpdateRequest;
import com.emocare.ai.dto.response.PageVO;
import com.emocare.ai.dto.response.Result;
import com.emocare.ai.dto.vo.NoteVO;
import com.emocare.ai.entity.UserNote;
import com.emocare.ai.security.SecurityUtils;
import com.emocare.ai.service.NoteService;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * 笔记控制器
 */
@RestController
@RequestMapping("/note")
public class NoteController {

    private final NoteService noteService;

    public NoteController(NoteService noteService) {
        this.noteService = noteService;
    }

    @PostMapping("/create")
    public Result<NoteVO> createNote(@RequestBody NoteCreateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserNote note = noteService.createNote(userId, request.getTitle(), request.getContent());
        return Result.success("笔记创建成功", toNoteVO(note));
    }

    @GetMapping("/list")
    public Result<PageVO<NoteVO>> getNotes(@RequestParam(defaultValue = "1") int page,
                                           @RequestParam(defaultValue = "10") int size) {
        Long userId = SecurityUtils.getCurrentUserId();
        IPage<UserNote> notePage = noteService.getUserNotes(userId, page, size);
        List<NoteVO> voList = notePage.getRecords().stream().map(this::toNoteVO).collect(Collectors.toList());
        PageVO<NoteVO> pageVO = PageVO.of(notePage.getCurrent(), notePage.getSize(), notePage.getTotal(), voList);
        return Result.pageVO(pageVO);
    }

    @GetMapping("/search")
    public Result<PageVO<NoteVO>> searchNotes(NoteSearchRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        int page = request.getPage() == null ? 1 : request.getPage();
        int size = request.getSize() == null ? 10 : request.getSize();

        IPage<UserNote> notePage = noteService.searchUserNotesByTitle(
                userId, request.getKeyword(), page, size);
        List<NoteVO> voList = notePage.getRecords().stream()
                .map(this::toNoteVO)
                .collect(Collectors.toList());
        PageVO<NoteVO> pageVO = PageVO.of(
                notePage.getCurrent(), notePage.getSize(), notePage.getTotal(), voList);
        return Result.pageVO(pageVO);
    }

    @GetMapping("/{id}")
    public Result<NoteVO> getNoteById(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserNote note = noteService.getNoteById(userId, id);
        if (note == null) {
            return Result.error(404, "笔记不存在或无权访问");
        }
        return Result.success(toNoteVO(note));
    }

    @DeleteMapping("/{id}")
    public Result<Void> deleteNote(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        noteService.deleteNote(userId, id);
        return Result.success("笔记删除成功", null);
    }

    @PutMapping("/{id}")
    public Result<NoteVO> updateNote(@PathVariable Long id, @RequestBody NoteUpdateRequest request) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserNote note = noteService.updateNote(userId, id, request.getTitle(), request.getContent());
        if (note == null) {
            return Result.error(404, "笔记不存在或无权访问");
        }
        return Result.success("笔记更新成功", toNoteVO(note));
    }

    @PostMapping("/{id}/analyze")
    public Result<NoteVO> analyzeNote(@PathVariable Long id) {
        Long userId = SecurityUtils.getCurrentUserId();
        UserNote note = noteService.analyzeNote(userId, id);
        if (note == null) {
            return Result.error(404, "笔记不存在或无权访问");
        }
        return Result.success("分析完成", toNoteVO(note));
    }

    private NoteVO toNoteVO(UserNote entity) {
        if (entity == null) return null;
        return NoteVO.builder()
                .id(entity.getId())
                .userId(entity.getUserId())
                .title(entity.getTitle())
                .content(entity.getContent())
                .emotionType(entity.getEmotionType())
                .emotionConfidence(entity.getEmotionConfidence())
                .riskLevel(entity.getRiskLevel())
                .analysisResult(entity.getAnalysisResult())
                .createTime(entity.getCreateTime())
                .build();
    }
}
