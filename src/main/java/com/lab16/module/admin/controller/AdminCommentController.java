package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.module.admin.vo.AdminCommentVO;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.comment.entity.Comment;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import com.lab16.security.SecurityUtils;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin comment operations.
 */
@RestController
@RequestMapping("/api/admin/comments")
public class AdminCommentController {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final UserProfileMapper userProfileMapper;

    public AdminCommentController(CommentMapper commentMapper, PostMapper postMapper, UserProfileMapper userProfileMapper) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
        this.userProfileMapper = userProfileMapper;
    }

    @GetMapping
    public Result<PageResult<AdminCommentVO>> page(
            @RequestParam(required = false) Long postId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Comment>()
                .eq(postId != null, Comment::getPostId, postId)
                .eq(userId != null, Comment::getUserId, userId)
                .eq(StringUtils.hasText(status), Comment::getStatus, status)
                .like(StringUtils.hasText(keyword), Comment::getContent, keyword)
                .ge(StringUtils.hasText(startDate), Comment::getCreateTime, parseStart(startDate))
                .le(StringUtils.hasText(endDate), Comment::getCreateTime, parseEnd(endDate))
                .orderByDesc(Comment::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords().stream().map(this::toVO).toList(), result.getTotal(), page, size));
    }

    /**
     * Deletes the requested resource for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Comment comment = commentMapper.selectById(id);
        if (comment != null && "NORMAL".equals(comment.getStatus())) {
            int deletedCount = 1;
            comment.setStatus("DELETED");
            comment.setDeletedBy(SecurityUtils.requireUserId());
            comment.setDeleteTime(LocalDateTime.now());
            commentMapper.updateById(comment);
            if (comment.getParentId() == null) {
                List<Comment> replies = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getPostId, comment.getPostId())
                        .eq(Comment::getRootId, comment.getId())
                        .eq(Comment::getStatus, "NORMAL"));
                for (Comment reply : replies) {
                    reply.setStatus("DELETED");
                    reply.setDeletedBy(SecurityUtils.requireUserId());
                    reply.setDeleteTime(LocalDateTime.now());
                    commentMapper.updateById(reply);
                }
                deletedCount += replies.size();
            }
            Post post = postMapper.selectById(comment.getPostId());
            if (post != null) {
                post.setCommentCount(Math.max(post.getCommentCount() - deletedCount, 0));
                postMapper.updateById(post);
            }
        }
        return Result.success();
    }

    /**
     * Converts data to vo for the API request.
     */
    private AdminCommentVO toVO(Comment comment) {
        AdminCommentVO vo = new AdminCommentVO();
        vo.setId(comment.getId());
        vo.setPostId(comment.getPostId());
        vo.setUserId(comment.getUserId());
        vo.setParentId(comment.getParentId());
        vo.setRootId(comment.getRootId());
        vo.setContent(comment.getContent());
        vo.setLikeCount(comment.getLikeCount());
        vo.setStatus(comment.getStatus());
        vo.setDeletedBy(comment.getDeletedBy());
        vo.setDeleteTime(comment.getDeleteTime());
        vo.setCreateTime(comment.getCreateTime());
        Post post = postMapper.selectById(comment.getPostId());
        if (post != null) {
            vo.setPostTitle(post.getTitle());
        }
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, comment.getUserId()));
        if (profile != null) {
            vo.setUserNickname(profile.getNickname());
        }
        return vo;
    }

    /**
     * Parses start for the API request.
     */
    private LocalDateTime parseStart(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).atStartOfDay() : null;
    }

    /**
     * Parses end for the API request.
     */
    private LocalDateTime parseEnd(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).plusDays(1).atStartOfDay().minusNanos(1) : null;
    }
}
