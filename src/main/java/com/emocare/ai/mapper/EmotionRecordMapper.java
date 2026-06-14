package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.EmotionRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 情绪记录 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface EmotionRecordMapper extends BaseMapper<EmotionRecord> {
}