package com.lab16.module.ai.service;

/**
 * 定义MBTI 提示词相关业务能力的服务接口。
 */
public interface MbtiPromptService {

    String buildPrompt(String mbti);

    String buildSystemPrompt(String mbti, String knowledgeContext);
}