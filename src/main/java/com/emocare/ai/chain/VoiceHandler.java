package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.EmotionResult;
import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.qwen.QwenAdapter;
import org.springframework.stereotype.Component;

/**
 * 语音情绪处理器
 */
@Component
public class VoiceHandler extends EmotionHandler {

    private final QwenAdapter qwenAdapter;

    public VoiceHandler(QwenAdapter qwenAdapter) {
        this.qwenAdapter = qwenAdapter;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getVoiceData() != null && context.getVoiceData().length > 0;
    }

    @Override
    protected void process(EmotionContext context) {
        byte[] audioData = context.getVoiceData();
        EmotionResult result = qwenAdapter.transcribeWithEmotion(audioData);
        context.setVoiceResult(result);
        if (result.getTranscription() != null && !result.getTranscription().isEmpty()) {
            context.setVoiceText(result.getTranscription());
        }
    }

    @Override
    public void streamAnalyze(EmotionContext context, StreamingCallback callback) {
        if (!shouldHandle(context)) {
            continueToNext(context, callback);
            return;
        }

        byte[] voiceData = context.getVoiceData();

        StreamingCallback voiceCallback = new StreamingCallback(
            chunk -> callback.onToken.accept(chunk),
            result -> {
                context.setVoiceResult(result);
                if (result.getTranscription() != null && !result.getTranscription().isEmpty()) {
                    context.setVoiceText(result.getTranscription());
                }
                continueToNext(context, callback);
            },
            error -> callback.onError.accept(error)
        );

        qwenAdapter.streamAnalyze(voiceCallback, voiceData);
    }
}