package com.emocare.ai.chain;

import com.emocare.ai.adapter.tencent.TencentAdapter;
import org.springframework.stereotype.Component;

/**
 * 表情情绪处理器
 */
@Component
public class FaceHandler extends EmotionHandler {

    private final TencentAdapter tencentAdapter;

    public FaceHandler(TencentAdapter tencentAdapter) {
        this.tencentAdapter = tencentAdapter;
    }

    @Override
    protected boolean shouldHandle(EmotionContext context) {
        return context.getFaceData() != null && context.getFaceData().length > 0;
    }

    @Override
    protected void process(EmotionContext context) {
        byte[] imageData = context.getFaceData();
        context.setFaceResult(tencentAdapter.extract(imageData));
    }
}