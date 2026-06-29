package com.emocare.ai.chain;

import com.emocare.ai.adapter.core.StreamingCallback;
import com.emocare.ai.adapter.dashscope.QwenVLAdapter;
import org.springframework.stereotype.Component;

/**
 * 表情情绪处理器
 */
@Component
public class FaceHandler extends EmotionHandler {

    private final QwenVLAdapter qwenVLAdapter;

    public FaceHandler(QwenVLAdapter qwenVLAdapter) {
        this.qwenVLAdapter = qwenVLAdapter;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getFaceData() != null && context.getFaceData().length > 0;
    }

    @Override
    protected void process(EmotionContext context) {
        byte[] imageData = context.getFaceData();
        context.setFaceResult(qwenVLAdapter.extract(imageData));
    }

    @Override
    public void streamAnalyze(EmotionContext context, StreamingCallback callback) {
        if (!shouldHandle(context)) {
            continueToNext(context, callback);
            return;
        }

        byte[] faceData = context.getFaceData();

        StreamingCallback faceCallback = new StreamingCallback(
            chunk -> callback.onToken.accept(chunk),
            result -> {
                context.setFaceResult(result);
                continueToNext(context, callback);
            },
            error -> callback.onError.accept(error)
        );

        qwenVLAdapter.streamAnalyze(faceCallback, faceData);
    }
}