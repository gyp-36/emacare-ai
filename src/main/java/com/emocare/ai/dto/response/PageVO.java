package com.emocare.ai.dto.response;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统一分页响应 VO
 * 【强制】所有分页列表接口必须返回此格式
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class PageVO<T> {
    private long page;      // 当前页码
    private long size;       // 每页大小
    private long total;      // 总记录数
    private List<T> records; // 数据列表

    public static <T> PageVO<T> of(long page, long size, long total, List<T> records) {
        return new PageVO<>(page, size, total, records);
    }

    public static <T> PageVO<T> empty(long page, long size) {
        return new PageVO<>(page, size, 0, List.of());
    }
}
