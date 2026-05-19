package com.lab16.module.ai.controller;

import com.lab16.common.result.Result;
import com.lab16.module.ai.dto.AiChatDTO;
import com.lab16.module.ai.dto.CreateAiConversationDTO;
import com.lab16.module.ai.service.AiConversationService;
import com.lab16.module.ai.vo.AiConversationVO;
import com.lab16.module.ai.vo.AiMessageVO;
import com.lab16.module.ai.vo.AiReplyVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for ai conversation operations.
 */
@RestController
@RequestMapping("/api/ai/conversations")
public class AiConversationController {

    private final AiConversationService aiConversationService;

    public AiConversationController(AiConversationService aiConversationService) {
        this.aiConversationService = aiConversationService;
    }

    /**
     * Handles the list flow for the API request.
     */
    @GetMapping
    public Result<List<AiConversationVO>> list() {
        return Result.success(aiConversationService.list(SecurityUtils.requireUserId()));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<AiConversationVO> create(@RequestBody CreateAiConversationDTO dto) {
        return Result.success(aiConversationService.create(dto, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the messages flow for the API request.
     */
    @GetMapping("/{id}/messages")
    public Result<List<AiMessageVO>> messages(@PathVariable Long id) {
        return Result.success(aiConversationService.messages(id, SecurityUtils.requireUserId()));
    }

    /**
     * Handles the chat flow for the API request.
     */
    @PostMapping("/{id}/chat")
    public Result<AiReplyVO> chat(@PathVariable Long id, @Valid @RequestBody AiChatDTO dto) {
        return Result.success(aiConversationService.chat(id, dto, SecurityUtils.requireUserId()));
    }
}
