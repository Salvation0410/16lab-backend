package com.lab16.module.ai.service;

import com.lab16.module.ai.vo.AiChatMessage;
import java.util.List;

/**
 * 定义Minimax相关业务能力的服务接口。
 */
public interface MinimaxService {

    String chat(String systemPrompt, String userContent);

    String chat(String systemPrompt, List<AiChatMessage> historyMessages, String userContent);
}