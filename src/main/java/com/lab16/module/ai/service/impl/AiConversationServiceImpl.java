package com.lab16.module.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.ai.dto.AiChatDTO;
import com.lab16.module.ai.dto.CreateAiConversationDTO;
import com.lab16.module.ai.entity.AiConversation;
import com.lab16.module.ai.entity.AiMessage;
import com.lab16.module.ai.mapper.AiConversationMapper;
import com.lab16.module.ai.mapper.AiMessageMapper;
import com.lab16.module.ai.service.AiConversationService;
import com.lab16.module.ai.service.MbtiKnowledgeService;
import com.lab16.module.ai.service.MbtiPromptService;
import com.lab16.module.ai.service.MinimaxService;
import com.lab16.module.ai.vo.AiChatMessage;
import com.lab16.module.ai.vo.AiConversationVO;
import com.lab16.module.ai.vo.AiMessageVO;
import com.lab16.module.ai.vo.AiReplyVO;
import com.lab16.module.comment.service.SensitiveWordService;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service implementation for ai conversation operations.
 */
@Service
public class AiConversationServiceImpl implements AiConversationService {

    private final AiConversationMapper conversationMapper;
    private final AiMessageMapper messageMapper;
    private final MbtiPromptService promptService;
    private final MinimaxService minimaxService;
    private final MbtiKnowledgeService knowledgeService;
    private final SensitiveWordService sensitiveWordService;

    public AiConversationServiceImpl(
            AiConversationMapper conversationMapper,
            AiMessageMapper messageMapper,
            MbtiPromptService promptService,
            MinimaxService minimaxService,
            MbtiKnowledgeService knowledgeService,
            SensitiveWordService sensitiveWordService) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
        this.promptService = promptService;
        this.minimaxService = minimaxService;
        this.knowledgeService = knowledgeService;
        this.sensitiveWordService = sensitiveWordService;
    }

    /**
     * Creates the requested resource.
     */
    @Override
    public AiConversationVO create(CreateAiConversationDTO dto, Long userId) {
        AiConversation entity = new AiConversation();
        entity.setUserId(userId);
        entity.setTitle(StringUtils.hasText(dto.getTitle()) ? dto.getTitle() : "新的对话");
        entity.setMbtiUsed(dto.getMbtiUsed());
        entity.setModelName("minimax");
        entity.setStatus("NORMAL");
        conversationMapper.insert(entity);
        return toConversationVO(entity);
    }

    /**
     * Handles the list flow.
     */
    @Override
    public List<AiConversationVO> list(Long userId) {
        return conversationMapper.selectList(new LambdaQueryWrapper<AiConversation>()
                        .eq(AiConversation::getUserId, userId)
                        .eq(AiConversation::getStatus, "NORMAL")
                        .orderByDesc(AiConversation::getUpdateTime))
                .stream()
                .map(this::toConversationVO)
                .toList();
    }

    /**
     * Handles the messages flow.
     */
    @Override
    public List<AiMessageVO> messages(Long conversationId, Long userId) {
        requireOwner(conversationId, userId);
        return messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getConversationId, conversationId)
                        .orderByAsc(AiMessage::getCreateTime))
                .stream()
                .map(this::toMessageVO)
                .toList();
    }

    /**
     * Handles the chat flow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public AiReplyVO chat(Long conversationId, AiChatDTO dto, Long userId) {
        AiConversation conversation = requireOwner(conversationId, userId);
        validateContent(dto.getContent());

        String mbti = normalizeMbti(StringUtils.hasText(dto.getMbtiUsed()) ? dto.getMbtiUsed() : conversation.getMbtiUsed());
        if (!StringUtils.hasText(mbti)) {
            String guideReply = "为了让我用更适合你的方式回复，你可以告诉我你的 MBTI 吗？例如 INFP、ENTJ。如果不确定，也可以先选择“不知道”。";
            return saveConversationTurn(conversationId, dto.getContent(), guideReply);
        }
        if (!mbti.equals(conversation.getMbtiUsed())) {
            conversation.setMbtiUsed(mbti);
            conversationMapper.updateById(conversation);
        }

        // 读取最近几轮数据库消息作为会话记忆，让模型保留上下文连续性。
        List<AiChatMessage> historyMessages = recentHistory(conversationId);
        String knowledgeContext = knowledgeService.buildKnowledgeContext(mbti);
        String systemPrompt = promptService.buildSystemPrompt(mbti, knowledgeContext);
        String reply = minimaxService.chat(systemPrompt, historyMessages, dto.getContent());

        return saveConversationTurn(conversationId, dto.getContent(), reply);
    }

    /**
     * Persists conversation turn.
     */
    private AiReplyVO saveConversationTurn(Long conversationId, String userContent, String reply) {
        AiMessage userMessage = new AiMessage();
        userMessage.setConversationId(conversationId);
        userMessage.setRole("USER");
        userMessage.setContent(userContent);
        messageMapper.insert(userMessage);

        AiMessage assistantMessage = new AiMessage();
        assistantMessage.setConversationId(conversationId);
        assistantMessage.setRole("ASSISTANT");
        assistantMessage.setContent(reply);
        messageMapper.insert(assistantMessage);

        return new AiReplyVO(userMessage.getId(), assistantMessage.getId(), reply);
    }

    /**
     * Validates content.
     */
    private void validateContent(String content) {
        List<String> hitWords = sensitiveWordService.hitWords(content);
        if (!hitWords.isEmpty()) {
            throw new BusinessException("AI提问包含不适宜内容，请修改后再发送");
        }
    }

    /**
     * Handles the recent history flow.
     */
    private List<AiChatMessage> recentHistory(Long conversationId) {
        return messageMapper.selectList(new LambdaQueryWrapper<AiMessage>()
                        .eq(AiMessage::getConversationId, conversationId)
                        .orderByDesc(AiMessage::getCreateTime)
                        .last("limit 10"))
                .stream()
                .sorted((left, right) -> left.getCreateTime().compareTo(right.getCreateTime()))
                .map(message -> new AiChatMessage(toMinimaxRole(message.getRole()), message.getContent()))
                .toList();
    }

    /**
     * Converts data to minimax role.
     */
    private String toMinimaxRole(String role) {
        if ("ASSISTANT".equalsIgnoreCase(role)) {
            return "assistant";
        }
        return "user";
    }

    /**
     * Handles the normalize mbti flow.
     */
    private String normalizeMbti(String mbti) {
        if (!StringUtils.hasText(mbti)) {
            return null;
        }
        String normalized = mbti.trim().toUpperCase();
        if (!normalized.matches("^[IE][NS][TF][JP](-[AT])?$")) {
            throw new BusinessException("MBTI格式不正确");
        }
        return normalized;
    }

    /**
     * Returns owner and fails when it is unavailable.
     */
    private AiConversation requireOwner(Long conversationId, Long userId) {
        AiConversation conversation = conversationMapper.selectById(conversationId);
        if (conversation == null || !conversation.getUserId().equals(userId)) {
            throw new BusinessException("AI会话不存在");
        }
        return conversation;
    }

    /**
     * Converts data to conversation vo.
     */
    private AiConversationVO toConversationVO(AiConversation entity) {
        AiConversationVO vo = new AiConversationVO();
        vo.setId(entity.getId());
        vo.setTitle(entity.getTitle());
        vo.setMbtiUsed(entity.getMbtiUsed());
        vo.setModelName(entity.getModelName());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }

    /**
     * Converts data to message vo.
     */
    private AiMessageVO toMessageVO(AiMessage entity) {
        AiMessageVO vo = new AiMessageVO();
        vo.setId(entity.getId());
        vo.setRole(entity.getRole());
        vo.setContent(entity.getContent());
        vo.setCreateTime(entity.getCreateTime());
        return vo;
    }
}
