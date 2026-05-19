package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.ai.entity.AiConversation;
import com.lab16.module.ai.entity.AiMessage;
import com.lab16.module.ai.mapper.AiConversationMapper;
import com.lab16.module.ai.mapper.AiMessageMapper;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin ai record operations.
 */
@RestController
@RequestMapping("/api/admin/ai")
public class AdminAiRecordController {

    private final AiConversationMapper conversationMapper;
    private final AiMessageMapper messageMapper;

    public AdminAiRecordController(AiConversationMapper conversationMapper, AiMessageMapper messageMapper) {
        this.conversationMapper = conversationMapper;
        this.messageMapper = messageMapper;
    }

    @GetMapping("/conversations")
    public Result<PageResult<AiConversation>> conversations(
            @RequestParam(required = false) Long userId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<AiConversation> result = conversationMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<AiConversation>()
                .eq(userId != null, AiConversation::getUserId, userId)
                .orderByDesc(AiConversation::getUpdateTime));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    @GetMapping("/conversations/{id}/messages")
    public Result<PageResult<AiMessage>> messages(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "20") Integer size) {
        if (conversationMapper.selectById(id) == null) {
            throw new BusinessException("AI会话不存在");
        }
        Page<AiMessage> result = messageMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<AiMessage>()
                .eq(AiMessage::getConversationId, id)
                .orderByAsc(AiMessage::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }
}
