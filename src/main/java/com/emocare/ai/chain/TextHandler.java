package com.emocare.ai.chain;

import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import org.springframework.stereotype.Component;

/**
 * 文本情绪处理器
 */
@Component
public class TextHandler extends EmotionHandler {

    private final DeepSeekAdapter deepSeekAdapter;

    public TextHandler(DeepSeekAdapter deepSeekAdapter) {
        this.deepSeekAdapter = deepSeekAdapter;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getTextContent() != null && !context.getTextContent().isEmpty();
    }

    @Override
    protected void process(EmotionContext context) {
        String text = context.getTextContent();
        context.setTextResult(deepSeekAdapter.analyze(text));
    }
}