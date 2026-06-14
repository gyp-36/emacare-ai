package com.emocare.ai.chain;

import com.emocare.ai.adapter.iflytek.IFlytekAdapter;
import org.springframework.stereotype.Component;

/**
 * 语音情绪处理器
 */
@Component
public class VoiceHandler extends EmotionHandler {

    private final IFlytekAdapter iflytekAdapter;

    public VoiceHandler(IFlytekAdapter iflytekAdapter) {
        this.iflytekAdapter = iflytekAdapter;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getVoiceData() != null && context.getVoiceData().length > 0;
    }

    @Override
    protected void process(EmotionContext context) {
        byte[] audioData = context.getVoiceData();
        context.setVoiceResult(iflytekAdapter.detect(audioData));
    }
}