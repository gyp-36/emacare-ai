package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 更新笔记请求（仅更新 title 和 content，情绪分析字段不允许通过此接口修改）
 */
@Data
public class NoteUpdateRequest {
    private String title;
    private String content;
}
