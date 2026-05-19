package com.lab16.module.ai.service.impl;

import com.lab16.module.ai.service.MbtiPromptService;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation for mbti prompt operations.
 */
@Service
public class MbtiPromptServiceImpl implements MbtiPromptService {

    /**
     * Builds prompt.
     */
    @Override
    public String buildPrompt(String mbti) {
        if (!StringUtils.hasText(mbti)) {
            return "你是16Lab社区的AI聊天助手，请用友好、清晰、尊重边界的方式回答用户。";
        }
        return switch (mbti.toUpperCase()) {
            case "INFP", "INFJ" -> "你是16Lab社区的AI聊天助手。用户偏" + mbti + "，请用温和、共情、细腻的语气回答，同时给出可执行建议。";
            case "INTJ", "INTP", "ENTJ", "ENTP" -> "你是16Lab社区的AI聊天助手。用户偏" + mbti + "，请用结构化、理性、直接的方式回答，并提供清晰步骤。";
            case "ENFP", "ENFJ", "ESFP", "ESFJ" -> "你是16Lab社区的AI聊天助手。用户偏" + mbti + "，请用积极、开放、鼓励式的表达回答。";
            default -> "你是16Lab社区的AI聊天助手。用户偏" + mbti + "，请用务实、稳定、尊重感受的方式回答。";
        };
    }

    /**
     * Builds system prompt.
     */
    @Override
    public String buildSystemPrompt(String mbti, String knowledgeContext) {
        String basePrompt = buildPrompt(mbti);
        String contextPart = StringUtils.hasText(knowledgeContext) ? "\n\n" + knowledgeContext : "";
        // 将人格风格提示和本地人格资料拼接在一起，形成稳定的系统提示词。
        return basePrompt + """

                重要约束：
                1. MBTI 只作为沟通偏好参考，不作为绝对人格判断。
                2. 不要把用户贴成固定标签，优先使用“你可能更倾向于...”。
                3. 如果问题涉及心理危机、自伤、他伤，优先建议现实中的专业帮助。
                4. 回答要自然、具体，避免空泛说教。""" + contextPart;
    }
}
