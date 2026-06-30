package com.emocare.ai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.emocare.ai.entity.UserNote;

/**
 * 用户笔记服务接口
 */
public interface NoteService {

    /**
     * 创建笔记（仅保存，不分析）
     */
    UserNote createNote(Long userId, String title, String content);

    /**
     * 获取用户笔记列表（分页）
     */
    IPage<UserNote> getUserNotes(Long userId, int page, int size);

    /**
     * 按标题模糊搜索当前用户的笔记（分页，仅匹配 title；关键词为空时返回全部笔记）
     *
     * @param userId  当前用户 ID
     * @param keyword 搜索关键词（null 或空白时回退为按时间倒序返回全部）
     * @param page    页码（从 1 开始）
     * @param size    每页大小
     */
    IPage<UserNote> searchUserNotesByTitle(Long userId, String keyword, int page, int size);

    /**
     * 获取单条笔记
     */
    UserNote getNoteById(Long userId, Long noteId);

    /**
     * 删除笔记
     */
    void deleteNote(Long userId, Long noteId);

    /**
     * 更新笔记的标题和内容（情绪分析相关字段保持不变）
     *
     * @param userId  当前用户 ID
     * @param noteId  笔记 ID
     * @param title   新标题
     * @param content 新内容
     * @return 更新后的笔记；笔记不存在或无权访问时返回 null
     */
    UserNote updateNote(Long userId, Long noteId, String title, String content);

    /**
     * AI分析笔记（调用DeepSeek）
     */
    UserNote analyzeNote(Long userId, Long noteId);
}
