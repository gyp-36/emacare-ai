package com.emocare.ai.enums;

import lombok.Getter;

/**
 * 错误码枚举
 * <p>
 * 格式：系统编码(2位) + 业务编码(4位)
 * 10xx - 系统错误
 * 20xx - 通用业务错误
 * 30xx - 用户相关错误
 * 40xx - 对话相关错误
 * 50xx - 情绪分析相关错误
 * 60xx - 报告相关错误
 */
@Getter
public enum ErrorCode {

    // ========== 系统错误 (10xx) ==========
    SYSTEM_ERROR(1001, "系统内部错误"),
    SERVICE_UNAVAILABLE(1002, "服务暂不可用"),
    RESOURCE_NOT_FOUND(1003, "资源不存在"),
    INVALID_PARAMETER(1004, "参数无效"),
    OPERATION_TIMEOUT(1005, "操作超时"),
    DATABASE_ERROR(1006, "数据库错误"),
    CACHE_ERROR(1007, "缓存错误"),
    FILE_UPLOAD_ERROR(1008, "文件上传失败"),
    FILE_DOWNLOAD_ERROR(1009, "文件下载失败"),

    // ========== 通用业务错误 (20xx) ==========
    BUSINESS_ERROR(2001, "业务处理失败"),
    DATA_NOT_FOUND(2002, "数据不存在"),
    DATA_ALREADY_EXISTS(2003, "数据已存在"),
    DATA_INVALID(2004, "数据无效"),
    PERMISSION_DENIED(2005, "无权限访问"),
    OPERATION_FORBIDDEN(2006, "操作被禁止"),
    ILLEGAL_ARGUMENT(2007, "非法参数"),
    REQUEST_TOO_FREQUENT(2008, "请求过于频繁"),
    VERIFICATION_CODE_ERROR(2009, "验证码错误"),
    VERIFICATION_CODE_EXPIRED(2010, "验证码已过期"),

    // ========== 用户相关错误 (30xx) ==========
    USER_NOT_FOUND(3001, "用户不存在"),
    USER_ALREADY_EXISTS(3002, "用户已存在"),
    USER_DISABLED(3003, "用户已被禁用"),
    USER_PASSWORD_ERROR(3004, "密码错误"),
    USER_PASSWORD_INVALID(3005, "密码格式不正确"),
    PASSWORD_NOT_MATCH(3006, "两次密码不一致"),
    OLD_PASSWORD_ERROR(3007, "原密码错误"),
    NICKNAME_ALREADY_EXISTS(3008, "昵称已被使用"),
    PHONE_ALREADY_EXISTS(3009, "手机号已被使用"),
    EMAIL_ALREADY_EXISTS(3010, "邮箱已被使用"),

    // ========== 认证授权错误 (31xx) ==========
    NOT_LOGIN(3101, "未登录或登录已过期"),
    TOKEN_INVALID(3102, "Token无效"),
    TOKEN_EXPIRED(3103, "Token已过期"),
    TOKEN_BLACKLISTED(3104, "Token已列入黑名单"),
    AUTHENTICATION_FAILED(3105, "认证失败"),
    AUTHORIZATION_FAILED(3106, "授权失败"),
    ACCOUNT_LOCKED(3107, "账户已被锁定"),

    // ========== 对话相关错误 (40xx) ==========
    CONVERSATION_NOT_FOUND(4001, "对话不存在"),
    CONVERSATION_ALREADY_EXISTS(4002, "对话已存在"),
    CONVERSATION_CLOSED(4003, "对话已结束"),
    CONVERSATION_LOCKED(4004, "对话已被锁定"),
    MESSAGE_NOT_FOUND(4005, "消息不存在"),
    MESSAGE_CONTENT_EMPTY(4006, "消息内容为空"),
    MESSAGE_TOO_LONG(4007, "消息内容过长"),
    SESSION_EXPIRED(4008, "会话已过期"),
    SESSION_COUNT_LIMIT(4009, "会话数量已达上限"),

    // ========== 情绪分析相关错误 (50xx) ==========
    EMOTION_ANALYSIS_FAILED(5001, "情绪分析失败"),
    EMOTION_TYPE_INVALID(5002, "无效的情绪类型"),
    TEXT_ANALYSIS_FAILED(5003, "文本分析失败"),
    VOICE_ANALYSIS_FAILED(5004, "语音分析失败"),
    FACE_ANALYSIS_FAILED(5005, "人脸分析失败"),
    IMAGE_QUALITY_LOW(5006, "图片质量过低"),
    IMAGE_FORMAT_INVALID(5007, "图片格式无效"),
    AI_SERVICE_ERROR(5008, "AI服务调用失败"),

    // ========== 报告相关错误 (60xx) ==========
    REPORT_NOT_FOUND(6001, "报告不存在"),
    REPORT_GENERATION_FAILED(6002, "报告生成失败"),
    REPORT_TYPE_INVALID(6003, "无效的报告类型"),
    REPORT_PERIOD_INVALID(6004, "无效的报告周期"),
    REPORT_ACCESS_DENIED(6005, "无权限访问该报告"),

    // ========== 知识库相关错误 (70xx) ==========
    KNOWLEDGE_NOT_FOUND(7001, "知识不存在"),
    KNOWLEDGE_CATEGORY_INVALID(7002, "无效的知识分类"),
    KNOWLEDGE_KEYWORD_EMPTY(7003, "关键词为空"),

    // ========== MinIO相关错误 (80xx) ==========
    MINIO_UPLOAD_FAILED(8001, "文件上传失败"),
    MINIO_DOWNLOAD_FAILED(8002, "文件下载失败"),
    MINIO_DELETE_FAILED(8003, "文件删除失败"),
    MINIO_BUCKET_NOT_FOUND(8004, "存储桶不存在"),
    FILE_SIZE_EXCEED(8005, "文件大小超出限制"),
    FILE_TYPE_NOT_ALLOWED(8006, "文件类型不允许");

    private final int code;
    private final String message;

    ErrorCode(int code, String message) {
        this.code = code;
        this.message = message;
    }

    public static ErrorCode fromCode(int code) {
        for (ErrorCode errorCode : values()) {
            if (errorCode.code == code) {
                return errorCode;
            }
        }
        return SYSTEM_ERROR;
    }

    public static ErrorCode fromCode(Integer code) {
        if (code == null) {
            return SYSTEM_ERROR;
        }
        return fromCode(code);
    }
}