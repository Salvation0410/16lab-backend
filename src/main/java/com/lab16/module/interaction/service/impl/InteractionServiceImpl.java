package com.lab16.module.interaction.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.comment.entity.Comment;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.interaction.entity.CommunityFollow;
import com.lab16.module.interaction.entity.Favorite;
import com.lab16.module.interaction.entity.Follow;
import com.lab16.module.interaction.entity.LikeRecord;
import com.lab16.module.interaction.mapper.CommunityFollowMapper;
import com.lab16.module.interaction.mapper.FavoriteMapper;
import com.lab16.module.interaction.mapper.FollowMapper;
import com.lab16.module.interaction.mapper.LikeRecordMapper;
import com.lab16.module.interaction.service.InteractionService;
import com.lab16.module.interaction.service.NotificationService;
import com.lab16.module.interaction.vo.ToggleResultVO;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.math.BigDecimal;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for interaction operations.
 */
@Service
public class InteractionServiceImpl implements InteractionService {

    private final LikeRecordMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final FollowMapper followMapper;
    private final CommunityFollowMapper communityFollowMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;
    private final UserProfileMapper userProfileMapper;
    private final CommunityMapper communityMapper;
    private final NotificationService notificationService;

    public InteractionServiceImpl(
            LikeRecordMapper likeMapper,
            FavoriteMapper favoriteMapper,
            FollowMapper followMapper,
            CommunityFollowMapper communityFollowMapper,
            PostMapper postMapper,
            CommentMapper commentMapper,
            UserProfileMapper userProfileMapper,
            CommunityMapper communityMapper,
            NotificationService notificationService) {
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.followMapper = followMapper;
        this.communityFollowMapper = communityFollowMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
        this.userProfileMapper = userProfileMapper;
        this.communityMapper = communityMapper;
        this.notificationService = notificationService;
    }

    /**
     * Converts data to ggle post like.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToggleResultVO togglePostLike(Long postId, Long userId) {
        Post post = requirePost(postId);
        ToggleResultVO result = toggleLike("POST", postId, userId);
        int delta = result.getActive() ? 1 : -1;
        post.setLikeCount(nonNegative(post.getLikeCount() + delta));
        post.setHotScore(BigDecimal.valueOf(post.getViewCount() + post.getLikeCount() * 3L));
        postMapper.updateById(post);
        addProfileCount(post.getUserId(), "like", delta);
        if (result.getActive()) {
            notifyIfNotSelf(post.getUserId(), userId, "LIKE", "帖子收到点赞",
                    "你的帖子《" + safeTitle(post.getTitle()) + "》收到一个点赞", "POST", postId);
        }
        return result;
    }

    /**
     * Converts data to ggle comment like.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToggleResultVO toggleCommentLike(Long commentId, Long userId) {
        Comment comment = commentMapper.selectById(commentId);
        if (comment == null || !"NORMAL".equals(comment.getStatus())) {
            throw new BusinessException("评论不存在");
        }
        ToggleResultVO result = toggleLike("COMMENT", commentId, userId);
        int delta = result.getActive() ? 1 : -1;
        comment.setLikeCount(nonNegative(comment.getLikeCount() + delta));
        commentMapper.updateById(comment);
        if (result.getActive()) {
            notifyIfNotSelf(comment.getUserId(), userId, "LIKE", "评论收到点赞",
                    "你的评论收到一个点赞", "COMMENT", commentId);
        }
        return result;
    }

    /**
     * Converts data to ggle favorite.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToggleResultVO toggleFavorite(Long postId, Long userId) {
        Post post = requirePost(postId);
        Favorite old = favoriteMapper.selectOne(new LambdaQueryWrapper<Favorite>().eq(Favorite::getUserId, userId).eq(Favorite::getPostId, postId));
        if (old != null) {
            favoriteMapper.deleteById(old);
            post.setFavoriteCount(nonNegative(post.getFavoriteCount() - 1));
            postMapper.updateById(post);
            addProfileCount(userId, "favorite", -1);
            return new ToggleResultVO(false);
        }
        Favorite favorite = new Favorite();
        favorite.setUserId(userId);
        favorite.setPostId(postId);
        favoriteMapper.insert(favorite);
        post.setFavoriteCount(post.getFavoriteCount() + 1);
        postMapper.updateById(post);
        addProfileCount(userId, "favorite", 1);
        notifyIfNotSelf(post.getUserId(), userId, "FAVORITE", "帖子被收藏",
                "你的帖子《" + safeTitle(post.getTitle()) + "》被收藏了", "POST", postId);
        return new ToggleResultVO(true);
    }

    /**
     * Converts data to ggle follow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToggleResultVO toggleFollow(Long targetUserId, Long userId) {
        if (targetUserId.equals(userId)) {
            throw new BusinessException("不能关注自己");
        }
        Follow old = followMapper.selectOne(new LambdaQueryWrapper<Follow>().eq(Follow::getFollowerId, userId).eq(Follow::getFollowingId, targetUserId));
        if (old != null) {
            followMapper.deleteById(old);
            addProfileCount(userId, "following", -1);
            addProfileCount(targetUserId, "follower", -1);
            return new ToggleResultVO(false);
        }
        Follow follow = new Follow();
        follow.setFollowerId(userId);
        follow.setFollowingId(targetUserId);
        followMapper.insert(follow);
        addProfileCount(userId, "following", 1);
        addProfileCount(targetUserId, "follower", 1);
        notifyIfNotSelf(targetUserId, userId, "FOLLOW", "新增关注",
                "有用户关注了你", "USER", userId);
        return new ToggleResultVO(true);
    }

    /**
     * Converts data to ggle community follow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public ToggleResultVO toggleCommunityFollow(Long communityId, Long userId) {
        Community community = communityMapper.selectById(communityId);
        if (community == null || !"ENABLED".equals(community.getStatus())) {
            throw new BusinessException("社区不存在");
        }
        CommunityFollow old = communityFollowMapper.selectOne(new LambdaQueryWrapper<CommunityFollow>().eq(CommunityFollow::getUserId, userId).eq(CommunityFollow::getCommunityId, communityId));
        if (old != null) {
            communityFollowMapper.deleteById(old);
            community.setFollowCount(nonNegative(community.getFollowCount() - 1));
            communityMapper.updateById(community);
            return new ToggleResultVO(false);
        }
        CommunityFollow follow = new CommunityFollow();
        follow.setUserId(userId);
        follow.setCommunityId(communityId);
        communityFollowMapper.insert(follow);
        community.setFollowCount(community.getFollowCount() + 1);
        communityMapper.updateById(community);
        return new ToggleResultVO(true);
    }

    /**
     * Converts data to ggle like.
     */
    private ToggleResultVO toggleLike(String targetType, Long targetId, Long userId) {
        LikeRecord old = likeMapper.selectOne(new LambdaQueryWrapper<LikeRecord>().eq(LikeRecord::getUserId, userId).eq(LikeRecord::getTargetType, targetType).eq(LikeRecord::getTargetId, targetId));
        if (old != null) {
            likeMapper.deleteById(old);
            return new ToggleResultVO(false);
        }
        LikeRecord record = new LikeRecord();
        record.setUserId(userId);
        record.setTargetType(targetType);
        record.setTargetId(targetId);
        likeMapper.insert(record);
        return new ToggleResultVO(true);
    }

    /**
     * Returns post and fails when it is unavailable.
     */
    private Post requirePost(Long postId) {
        Post post = postMapper.selectById(postId);
        if (post == null || !"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException("帖子不存在");
        }
        return post;
    }

    /**
     * Handles the add profile count flow.
     */
    private void addProfileCount(Long userId, String field, int delta) {
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId));
        if (profile == null) {
            return;
        }
        switch (field) {
            case "like" -> profile.setLikeCount(nonNegative(profile.getLikeCount() + delta));
            case "favorite" -> profile.setFavoriteCount(nonNegative(profile.getFavoriteCount() + delta));
            case "following" -> profile.setFollowingCount(nonNegative(profile.getFollowingCount() + delta));
            case "follower" -> profile.setFollowerCount(nonNegative(profile.getFollowerCount() + delta));
            default -> {
                return;
            }
        }
        userProfileMapper.updateById(profile);
    }

    /**
     * Handles the non negative flow.
     */
    private int nonNegative(int value) {
        return Math.max(value, 0);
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
