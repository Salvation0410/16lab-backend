package com.lab16.module.ai.service;

import com.lab16.module.ai.vo.AiChatMessage;
import java.util.List;

/**
 * Service contract for minimax operations.
 */
public interface MinimaxService {

    String chat(String systemPrompt, String userContent);

    String chat(String systemPrompt, List<AiChatMessage> historyMessages, String userContent);
}
