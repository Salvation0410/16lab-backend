package com.lab16.module.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.module.comment.dto.CreateCommentDTO;
import com.lab16.module.comment.entity.Comment;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.comment.service.CommentService;
import com.lab16.module.comment.service.SensitiveWordService;
import com.lab16.module.comment.vo.CommentVO;
import com.lab16.module.interaction.service.NotificationService;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for comment operations.
 */
@Service
public class CommentServiceImpl implements CommentService {

    private final CommentMapper commentMapper;
    private final PostMapper postMapper;
    private final SensitiveWordService sensitiveWordService;
    private final NotificationService notificationService;

    public CommentServiceImpl(
            CommentMapper commentMapper,
            PostMapper postMapper,
            SensitiveWordService sensitiveWordService,
            NotificationService notificationService) {
        this.commentMapper = commentMapper;
        this.postMapper = postMapper;
        this.sensitiveWordService = sensitiveWordService;
        this.notificationService = notificationService;
    }

    /**
     * Handles the list flow.
     */
    @Override
    public PageResult<CommentVO> list(Long postId, Integer page, Integer size) {
        Page<Comment> result = commentMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Comment>()
                .eq(Comment::getPostId, postId)
                .eq(Comment::getStatus, "NORMAL")
                .isNull(Comment::getParentId)
                .orderByDesc(Comment::getCreateTime));
        return new PageResult<>(result.getRecords().stream().map(this::toVOWithReplies).toList(), result.getTotal(), page, size);
    }

    /**
     * Creates the requested resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO create(Long postId, CreateCommentDTO dto, Long userId) {
        validateContent(dto.getContent());
        Post post = postMapper.selectById(postId);
        if (post == null || !"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException("帖子不存在");
        }
        Comment comment = new Comment();
        comment.setPostId(postId);
        comment.setUserId(userId);
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus("NORMAL");
        commentMapper.insert(comment);
        post.setCommentCount(post.getCommentCount() + 1);
        postMapper.updateById(post);
        notifyIfNotSelf(post.getUserId(), userId, "COMMENT", "帖子收到评论",
                "你的帖子《" + safeTitle(post.getTitle()) + "》收到一条评论", "POST", postId);
        return toVO(comment);
    }

    /**
     * Creates a reply for the target resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public CommentVO reply(Long commentId, CreateCommentDTO dto, Long userId) {
        validateContent(dto.getContent());
        Comment parent = commentMapper.selectById(commentId);
        if (parent == null || !"NORMAL".equals(parent.getStatus())) {
            throw new BusinessException("评论不存在");
        }
        Comment comment = new Comment();
        comment.setPostId(parent.getPostId());
        comment.setUserId(userId);
        comment.setParentId(parent.getId());
        comment.setRootId(parent.getRootId() == null ? parent.getId() : parent.getRootId());
        comment.setContent(dto.getContent());
        comment.setLikeCount(0);
        comment.setStatus("NORMAL");
        commentMapper.insert(comment);
        incrementPostCommentCount(parent.getPostId(), 1);
        notifyIfNotSelf(parent.getUserId(), userId, "COMMENT", "评论收到回复",
                "你的评论收到一条回复", "COMMENT", parent.getId());
        return toVO(comment);
    }

    /**
     * Deletes the requested resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || !"NORMAL".equals(comment.getStatus()) || !comment.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该评论");
        }
        int deletedCount = 1;
        comment.setStatus("DELETED");
        comment.setDeletedBy(userId);
        commentMapper.updateById(comment);
        if (comment.getParentId() == null) {
            List<Comment> replies = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                    .eq(Comment::getPostId, comment.getPostId())
                    .eq(Comment::getRootId, comment.getId())
                    .eq(Comment::getStatus, "NORMAL"));
            for (Comment reply : replies) {
                reply.setStatus("DELETED");
                reply.setDeletedBy(userId);
                commentMapper.updateById(reply);
            }
            deletedCount += replies.size();
        }
        incrementPostCommentCount(comment.getPostId(), -deletedCount);
    }

    /**
     * Validates content.
     */
    private void validateContent(String content) {
        List<String> hitWords = sensitiveWordService.hitWords(content);
        if (!hitWords.isEmpty()) {
            throw new BusinessException("评论包含不适宜内容，请修改后再发布");
        }
    }

    /**
     * Converts data to vo.
     */
    private CommentVO toVO(Comment comment) {
        CommentVO vo = new CommentVO();
        vo.setId(comment.getId());
        vo.setPostId(comment.getPostId());
        vo.setUserId(comment.getUserId());
        vo.setParentId(comment.getParentId());
        vo.setRootId(comment.getRootId());
        vo.setContent(comment.getContent());
        vo.setLikeCount(comment.getLikeCount());
        vo.setCreateTime(comment.getCreateTime());
        vo.setReplyCount(0);
        vo.setReplies(List.of());
        return vo;
    }

    /**
     * Converts data to vo with replies.
     */
    private CommentVO toVOWithReplies(Comment comment) {
        CommentVO vo = toVO(comment);
        List<CommentVO> replies = commentMapper.selectList(new LambdaQueryWrapper<Comment>()
                        .eq(Comment::getPostId, comment.getPostId())
                        .eq(Comment::getStatus, "NORMAL")
                        .eq(Comment::getRootId, comment.getId())
                        .orderByAsc(Comment::getCreateTime))
                .stream()
                .map(this::toVO)
                .toList();
        vo.setReplies(replies);
        vo.setReplyCount(replies.size());
        return vo;
    }

    /**
     * Increments post comment count.
     */
    private void incrementPostCommentCount(Long postId, int delta) {
        Post post = postMapper.selectById(postId);
        if (post != null) {
            post.setCommentCount(Math.max(post.getCommentCount() + delta, 0));
            postMapper.updateById(post);
        }
    }

    /**
     * Handles the notify if not self flow.
     */
    private void notifyIfNotSelf(Long receiverId, Long actorId, String type, String title, String content, String targetType, Long targetId) {
        if (receiverId != null && !receiverId.equals(actorId)) {
            notificationService.create(receiverId, type, title, content, targetType, targetId);
        }
    }

    /**
     * Returns a safe title value.
     */
    private String safeTitle(String title) {
        if (title == null || title.isBlank()) {
            return "未命名帖子";
        }
        return title;
    }
}
