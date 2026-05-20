package com.lab16.module.ai.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.ai.entity.AiConversation;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责AI 会话数据访问的 Mapper 接口。
 */
@Mapper
public interface AiConversationMapper extends BaseMapper<AiConversation> {
}