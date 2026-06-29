package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.StreamingCallback;

/**
 * 情绪分析处理器抽象类
 */
public abstract class EmotionHandler {

    protected EmotionHandler next;

    public EmotionHandler setNext(EmotionHandler next) {
        this.next = next;
        return next;
    }

    /**
     * 处理情绪分析（模板方法）
     */
    public void handle(EmotionContext context) {
        if (shouldHandle(context)) {
            process(context);
        }
        if (next != null) {
            next.handle(context);
        }
    }

    /**
     * 流式处理 - 各子类实现
     * 调用适配器的流式分析，在 onComplete 中继续下一个 handler
     */
    public abstract void streamAnalyze(EmotionContext context, StreamingCallback callback);

    /**
     * 继续执行下一个 handler
     */
    protected void continueToNext(EmotionContext context, StreamingCallback callback) {
        if (next != null) {
            next.streamAnalyze(context, callback);
        } else {
            // 最后一个 handler 执行完成回调
            callback.onComplete.accept(null);
        }
    }

    /**
     * 判断是否需要处理
     */
    protected abstract boolean shouldHandle(EmotionContext context);

    /**
     * 具体处理逻辑
     */
    protected abstract void process(EmotionContext context);
}