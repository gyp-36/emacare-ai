package com.emocare.ai.constant;

/**
 * Redis Key 常量类
 * 提供统一的 Redis key 命名规范
 */
public final class RedisKeys {

    private RedisKeys() {
    }

    // ==================== 前缀常量 ====================

    public static final String USER_PREFIX = "user:";
    public static final String SESSION_PREFIX = "session:";
    public static final String CACHE_PREFIX = "cache:";
    public static final String RATE_LIMIT_PREFIX = "ratelimit:";
    public static final String VERIFY_CODE_PREFIX = "verifycode:";
    public static final String LOCK_PREFIX = "lock:";
    public static final String EMOTION_PREFIX = "emotion:";
    public static final String CONVERSATION_PREFIX = "conversation:";

    // ==================== Key 模板 ====================

    public static final String USER_SESSION = "session:user:%d";
    public static final String TOKEN_BLACKLIST = "blacklist:token:%s";
    public static final String LOGIN_ATTEMPT = "login:attempt:%s";
    public static final String PHONE_VERIFY_CODE = "verifycode:phone:%s";
    public static final String EMAIL_VERIFY_CODE = "verifycode:email:%s";
    public static final String IP_RATE_LIMIT = "ratelimit:ip:%s";
    public static final String USER_API_RATE_LIMIT = "ratelimit:user:%d:api:%s";
    public static final String DISTRIBUTED_LOCK = "lock:%s";
    public static final String USER_LOCK = "lock:user:%d:%s";
    public static final String KNOWLEDGE_CACHE = "cache:knowledge:%d";
    public static final String EMOTION_RECORD = "emotion:user:%d:record:%d";
    public static final String EMOTION_ANALYSIS = "emotion:analysis:user:%d:conv:%d";
    public static final String CONVERSATION_HISTORY = "conversation:history:%d";
    public static final String USER_CONVERSATION_LIST = "conversation:user:%d:list";
    public static final String CONVERSATION_CONTEXT = "conversation:context:%d";

    // ==================== 流式消息缓冲 ====================

    /** Hash：累积 token + 情绪结果 + 状态，TTL 30 分钟 */
    public static final String CHAT_STREAM_BUFFER = "chat:stream:buffer:%d";

    /** String：落库幂等锁，SET NX EX 30s */
    public static final String CHAT_STREAM_LOCK = "chat:stream:lock:%d";
}
