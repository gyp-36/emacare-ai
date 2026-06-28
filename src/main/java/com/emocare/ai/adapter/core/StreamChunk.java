package com.emocare.ai.adapter.core;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 单个流式分片
 * phase  — 当前阶段
 * stage  — 阶段内的可读标签（llm_token / audio_decode / voice_detect / image_load / face_detect ...）
 * token  — 本分片的文本内容
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class StreamChunk {
    private StreamPhase phase;
    private String stage;
    private String token;

    public static StreamChunk raw(String stage, String token) {
        return new StreamChunk(StreamPhase.RAW, stage, token);
    }
}