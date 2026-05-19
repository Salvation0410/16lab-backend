package com.lab16.module.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.ai.entity.AiMessage;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for ai message persistence operations.
 */
@Mapper
public interface AiMessageMapper extends BaseMapper<AiMessage> {
}
