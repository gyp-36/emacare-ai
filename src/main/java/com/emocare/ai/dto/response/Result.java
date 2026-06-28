package com.emocare.ai.dto.response;

import com.emocare.ai.enums.ErrorCode;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * 统一响应结果
 * 【强制】所有 API 必须返回此格式
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class Result<T> {
    private int code;
    private String message;
    private T data;
    private Long page;
    private Long size;
    private Long total;

    public static <T> Result<T> success() {
        return new Result<>(200, "success", null, null, null, null);
    }

    public static <T> Result<T> success(T data) {
        return new Result<>(200, "success", data, null, null, null);
    }

    public static <T> Result<T> success(String message, T data) {
        return new Result<>(200, message, data, null, null, null);
    }

    public static <T> Result<T> error(ErrorCode errorCode) {
        return new Result<>(errorCode.getCode(), errorCode.getMessage(), null, null, null, null);
    }

    public static <T> Result<T> error(ErrorCode errorCode, String message) {
        return new Result<>(errorCode.getCode(), message, null, null, null, null);
    }

    public static <T> Result<T> error(int code, String message) {
        return new Result<>(code, message, null, null, null, null);
    }

    public static <T> Result<T> error(String message) {
        return new Result<>(500, message, null, null, null, null);
    }

    /**
     * 返回分页数据
     */
    public static <T> Result<List<T>> page(long page, long size, long total, List<T> records) {
        return new Result<>(200, "success", records, page, size, total);
    }

    /**
     * 返回分页数据（通用）
     */
    public static <T> Result<T> page(long page, long size, long total, T data) {
        return new Result<>(200, "success", data, page, size, total);
    }

    /**
     * 返回 PageVO 分页数据
     */
    public static <T> Result<PageVO<T>> pageVO(PageVO<T> pageVO) {
        return new Result<>(200, "success", pageVO, pageVO.getPage(), pageVO.getSize(), pageVO.getTotal());
    }
}