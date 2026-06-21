package com.emocare.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.emocare.ai.entity.MessageAttachment;
import org.apache.ibatis.annotations.Mapper;

/**
 * 消息附件 Mapper
 * 【强制】所有查询必须明确指定字段，禁止使用 SELECT *
 */
@Mapper
public interface MessageAttachmentMapper extends BaseMapper<MessageAttachment> {
}
