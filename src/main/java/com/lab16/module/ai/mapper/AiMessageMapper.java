package com.lab16.module.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.ai.entity.AiMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责AI 消息数据访问的 Mapper 接口。
 */
@Mapper
public interface AiMessageMapper extends BaseMapper<AiMessage> {
}