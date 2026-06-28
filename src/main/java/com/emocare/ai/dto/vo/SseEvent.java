package com.emocare.ai.dto.vo;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * SSE 事件统一封装
 * name: start / chunk / emotion / risk / done / error
 * data: 任意可序列化对象（Map / 字符串 / 数字）
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class SseEvent {
    private String name;
    private Object data;

    public static SseEvent of(String name, Object data) {
        return new SseEvent(name, data);
    }

    public static SseEvent start(Object data)            { return of("start", data); }
    public static SseEvent chunk(Object data)            { return of("chunk", data); }
    public static SseEvent interimDone(Object data)      { return of("interim_done", data); }
    public static SseEvent emotion(Object data)          { return of("emotion", data); }
    public static SseEvent risk(Object data)             { return of("risk", data); }
    public static SseEvent done(Object data)             { return of("done", data); }
    public static SseEvent error(Object data)            { return of("error", data); }

    public static final String EVENT_INTERIM_DONE = "interim_done";
}