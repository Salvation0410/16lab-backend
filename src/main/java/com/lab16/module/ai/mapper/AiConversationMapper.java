package com.lab16.module.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.ai.entity.AiConversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for ai conversation persistence operations.
 */
@Mapper
public interface AiConversationMapper extends BaseMapper<AiConversation> {
}
