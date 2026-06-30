package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.UserNote;
import org.apache.ibatis.annotations.Mapper;

/**
 * 用户笔记 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface UserNoteMapper extends BaseMapper<UserNote> {
}
