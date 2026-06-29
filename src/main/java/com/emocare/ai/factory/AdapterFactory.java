package com.emocare.ai.factory;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.dashscope.QwenVLAdapter;
import com.emocare.ai.adapter.qwen.QwenAdapter;
import com.emocare.ai.enums.InputType;
import org.springframework.stereotype.Component;

/**
 * AI 适配器工厂
 */
@Component
public class AdapterFactory {

    private final DeepSeekAdapter deepSeekAdapter;
    private final QwenAdapter qwenAdapter;
    private final QwenVLAdapter qwenVLAdapter;

    public AdapterFactory(DeepSeekAdapter deepSeekAdapter,
                         QwenAdapter qwenAdapter,
                         QwenVLAdapter qwenVLAdapter) {
        this.deepSeekAdapter = deepSeekAdapter;
        this.qwenAdapter = qwenAdapter;
        this.qwenVLAdapter = qwenVLAdapter;
    }

    /**
     * 根据输入类型获取对应的适配器
     */
    public EmotionAnalyzer getAnalyzer(InputType inputType) {
        return switch (inputType) {
            case TEXT -> deepSeekAdapter;
            case VOICE -> qwenAdapter;
            case FACE -> qwenVLAdapter;
        };
    }

    public EmotionAnalyzer getTextAnalyzer() {
        return deepSeekAdapter;
    }

    public EmotionAnalyzer getVoiceAnalyzer() {
        return qwenAdapter;
    }

    public EmotionAnalyzer getFaceAnalyzer() {
        return qwenVLAdapter;
    }
}