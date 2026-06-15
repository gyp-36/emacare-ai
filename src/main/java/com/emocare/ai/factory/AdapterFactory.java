package com.emocare.ai.factory;

import com.emocare.ai.adapter.core.EmotionAnalyzer;
import com.emocare.ai.adapter.deepseek.DeepSeekAdapter;
import com.emocare.ai.adapter.iflytek.IFlytekAdapter;
import com.emocare.ai.adapter.tencent.TencentAdapter;
import com.emocare.ai.enums.InputType;
import org.springframework.stereotype.Component;

/**
 * AI 适配器工厂
 */
@Component
public class AdapterFactory {

    private final DeepSeekAdapter deepSeekAdapter;
    private final IFlytekAdapter iflytekAdapter;
    private final TencentAdapter tencentAdapter;

    public AdapterFactory(DeepSeekAdapter deepSeekAdapter,
                         IFlytekAdapter iflytekAdapter,
                         TencentAdapter tencentAdapter) {
        this.deepSeekAdapter = deepSeekAdapter;
        this.iflytekAdapter = iflytekAdapter;
        this.tencentAdapter = tencentAdapter;
    }

    /**
     * 根据输入类型获取对应的适配器
     */
    public EmotionAnalyzer getAnalyzer(InputType inputType) {
        return switch (inputType) {
            case TEXT -> deepSeekAdapter;
            case VOICE -> iflytekAdapter;
            case FACE -> tencentAdapter;
        };
    }

    public EmotionAnalyzer getTextAnalyzer() {
        return deepSeekAdapter;
    }

    public EmotionAnalyzer getVoiceAnalyzer() {
        return iflytekAdapter;
    }

    public EmotionAnalyzer getFaceAnalyzer() {
        return tencentAdapter;
    }
}