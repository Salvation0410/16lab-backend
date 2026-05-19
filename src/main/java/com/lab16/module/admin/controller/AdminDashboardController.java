package com.lab16.module.admin.controller;

import com.lab16.common.result.Result;
import com.lab16.module.ai.mapper.AiConversationMapper;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.user.mapper.UserMapper;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin dashboard operations.
 */
@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final AiConversationMapper aiConversationMapper;

    public AdminDashboardController(UserMapper userMapper, PostMapper postMapper, CommentMapper commentMapper, AiConversationMapper aiConversationMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.aiConversationMapper = aiConversationMapper;
    }

    /**
     * Handles the statistics flow for the API request.
     */
    @GetMapping("/statistics")
    public Result<Map<String, Object>> statistics() {
        return Result.success(Map.of(
                "userCount", userMapper.selectCount(null),
                "postCount", postMapper.selectCount(null),
                "commentCount", commentMapper.selectCount(null),
                "aiConversationCount", aiConversationMapper.selectCount(null)));
    }
}
