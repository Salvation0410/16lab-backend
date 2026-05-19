package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.result.Result;
import com.lab16.module.ai.mapper.AiConversationMapper;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.report.entity.Report;
import com.lab16.module.report.mapper.ReportMapper;
import com.lab16.module.user.mapper.UserMapper;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin statistics operations.
 */
@RestController
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {

    private final UserMapper userMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final ReportMapper reportMapper;
    private final AiConversationMapper aiConversationMapper;

    public AdminStatisticsController(UserMapper userMapper, PostMapper postMapper, CommentMapper commentMapper, ReportMapper reportMapper, AiConversationMapper aiConversationMapper) {
        this.userMapper = userMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.reportMapper = reportMapper;
        this.aiConversationMapper = aiConversationMapper;
    }

    /**
     * Handles the overview flow for the API request.
     */
    @GetMapping
    public Result<Map<String, Object>> overview() {
        return Result.success(Map.of(
                "userCount", userMapper.selectCount(null),
                "publishedPostCount", postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getStatus, "PUBLISHED")),
                "pendingPostCount", postMapper.selectCount(new LambdaQueryWrapper<Post>().eq(Post::getStatus, "PENDING")),
                "commentCount", commentMapper.selectCount(null),
                "pendingReportCount", reportMapper.selectCount(new LambdaQueryWrapper<Report>().eq(Report::getStatus, "PENDING")),
                "aiConversationCount", aiConversationMapper.selectCount(null)));
    }
}
