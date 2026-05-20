package com.lab16.module.ai.service;

import com.lab16.module.ai.dto.AiChatDTO;
import com.lab16.module.ai.dto.CreateAiConversationDTO;
import com.lab16.module.ai.vo.AiConversationVO;
import com.lab16.module.ai.vo.AiMessageVO;
import com.lab16.module.ai.vo.AiReplyVO;
import java.util.List;

/**
 * 定义AI 会话相关业务能力的服务接口。
 */
public interface AiConversationService {

    AiConversationVO create(CreateAiConversationDTO dto, Long userId);

    List<AiConversationVO> list(Long userId);

    List<AiMessageVO> messages(Long conversationId, Long userId);

    AiReplyVO chat(Long conversationId, AiChatDTO dto, Long userId);
}