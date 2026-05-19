package com.lab16.module.ai.service;

/**
 * Service contract for mbti prompt operations.
 */
public interface MbtiPromptService {

    String buildPrompt(String mbti);

    String buildSystemPrompt(String mbti, String knowledgeContext);
}
