package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 创建笔记请求
 */
@Data
public class NoteCreateRequest {
    private String title;
    private String content;
}
