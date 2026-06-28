package com.emocare.ai.service;

import cn.dev33.satoken.context.mock.SaTokenContextMockUtil;
import cn.dev33.satoken.stp.StpUtil;
import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.iflytek.IFlytekAdapter;
import com.emocare.ai.adapter.tencent.TencentAdapter;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

import java.util.Base64;

/**
 * 流式对话服务 — 三模态分发
 * 把 SendMessageRequest 的 contentType 路由到对应适配器，并把回调下沉给调用方
 */
@Slf4j
@Service
public class StreamingChatService {

    private final DeepSeekAdapter deepSeekAdapter;
    private final IFlytekAdapter iflytekAdapter;
    private final TencentAdapter tencentAdapter;

    public StreamingChatService(DeepSeekAdapter deepSeekAdapter,
                                 IFlytekAdapter iflytekAdapter,
                                 TencentAdapter tencentAdapter) {
        this.deepSeekAdapter = deepSeekAdapter;
        this.iflytekAdapter = iflytekAdapter;
        this.tencentAdapter = tencentAdapter;
    }

    public static final int CONTENT_TYPE_TEXT  = 1;
    public static final int CONTENT_TYPE_VOICE = 2;
    public static final int CONTENT_TYPE_FACE  = 3;

    /**
     * 异步分发到对应适配器，调用方通过 callback 接收流式事件
     */
    @Async("taskExecutor")
    public void dispatch(String token, Long userId, int contentType, Object input, StreamingCallback callback) {
        try {
            // 在异步线程中恢复 SaToken 上下文
            if (token != null) {
                SaTokenContextMockUtil.setMockContext(() -> {
                    StpUtil.setTokenValueToStorage(token);
                    doAnalyze(contentType, input, callback);
                });
            } else {
                doAnalyze(contentType, input, callback);
            }
        } catch (Exception e) {
            log.error("流式分发失败 contentType={}", contentType, e);
            callback.onError.accept(e);
        }
    }

    private void doAnalyze(int contentType, Object input, StreamingCallback callback) {
        EmotionAnalyzer analyzer = pick(contentType);
        if (analyzer == null) {
            callback.onError.accept(new IllegalArgumentException("不支持的 contentType: " + contentType));
            return;
        }
        log.info("流式分发 contentType={} → {}", contentType, analyzer.getClass().getSimpleName());
        analyzer.streamAnalyze(callback, input);
    }

    public static byte[] decodeBase64(String base64) {
        if (base64 == null || base64.isBlank()) {
            return new byte[0];
        }
        try {
            return Base64.getDecoder().decode(base64);
        } catch (IllegalArgumentException e) {
            log.warn("base64 解码失败，使用原内容: {}", e.getMessage());
            return base64.getBytes();
        }
    }

    private EmotionAnalyzer pick(int contentType) {
        return switch (contentType) {
            case CONTENT_TYPE_TEXT  -> deepSeekAdapter;
            case CONTENT_TYPE_VOICE -> iflytekAdapter;
            case CONTENT_TYPE_FACE  -> tencentAdapter;
            default -> null;
        };
    }
}