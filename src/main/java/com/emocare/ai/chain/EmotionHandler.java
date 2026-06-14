package com.emocare.ai.chain;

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
     * 判断是否需要处理
     */
    protected abstract boolean shouldHandle(EmotionContext context);

    /**
     * 具体处理逻辑
     */
    protected abstract void process(EmotionContext context);
}