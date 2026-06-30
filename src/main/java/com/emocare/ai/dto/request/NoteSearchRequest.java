package com.emocare.ai.dto.request;

import lombok.Data;

/**
 * 笔记搜索请求参数（按标题模糊匹配）
 */
@Data
public class NoteSearchRequest {

    private Integer page;

    private Integer size;

    /**
     * 关键词（模糊匹配 title，留空时返回当前用户全部笔记）
     */
    private String keyword;
}
