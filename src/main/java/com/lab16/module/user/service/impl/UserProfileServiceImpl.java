package com.lab16.module.user.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.module.interaction.entity.Follow;
import com.lab16.module.interaction.entity.Favorite;
import com.lab16.module.interaction.mapper.FavoriteMapper;
import com.lab16.module.interaction.mapper.FollowMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.user.dto.UpdateMbtiDTO;
import com.lab16.module.user.dto.UpdateProfileDTO;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.entity.UserMbtiHistory;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.mapper.UserMbtiHistoryMapper;
import com.lab16.module.user.mapper.UserProfileMapper;
import com.lab16.module.user.service.UserProfileService;
import com.lab16.module.user.vo.MbtiHistoryVO;
import com.lab16.module.user.vo.UserHomeVO;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service implementation for user profile operations.
 */
@Service
public class UserProfileServiceImpl implements UserProfileService {

    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final UserMbtiHistoryMapper historyMapper;
    private final FollowMapper followMapper;
    private final FavoriteMapper favoriteMapper;
    private final PostMapper postMapper;

    public UserProfileServiceImpl(
            UserMapper userMapper,
            UserProfileMapper userProfileMapper,
            UserMbtiHistoryMapper historyMapper,
            FollowMapper followMapper,
            FavoriteMapper favoriteMapper,
            PostMapper postMapper) {
        this.userMapper = userMapper;
        this.userProfileMapper = userProfileMapper;
        this.historyMapper = historyMapper;
        this.followMapper = followMapper;
        this.favoriteMapper = favoriteMapper;
        this.postMapper = postMapper;
    }

    /**
     * Returns user home.
     */
    @Override
    public UserHomeVO getUserHome(Long targetUserId, Long currentUserId) {
        User user = userMapper.selectById(targetUserId);
        UserProfile profile = getProfile(targetUserId);
        if (user == null || profile == null) {
            throw new BusinessException("用户不存在");
        }
        UserHomeVO vo = new UserHomeVO();
        vo.setUserId(targetUserId);
        vo.setUsername(user.getUsername());
        vo.setNickname(profile.getNickname());
        vo.setAvatarUrl(profile.getAvatarUrl());
        vo.setBio(profile.getBio());
        vo.setMbtiVisible(profile.getMbtiVisible() == 1);
        vo.setCurrentMbti(vo.getMbtiVisible() ? profile.getCurrentMbti() : null);
        vo.setLikeCount(profile.getLikeCount());
        vo.setPostCount(profile.getPostCount());
        vo.setFavoriteCount(profile.getFavoriteCount());
        vo.setFollowingCount(profile.getFollowingCount());
        vo.setFollowerCount(profile.getFollowerCount());
        vo.setFollowed(currentUserId != null && followMapper.selectCount(new LambdaQueryWrapper<Follow>()
                .eq(Follow::getFollowerId, currentUserId)
                .eq(Follow::getFollowingId, targetUserId)) > 0);
        return vo;
    }

    /**
     * Updates profile.
     */
    @Override
    public void updateProfile(UpdateProfileDTO dto, Long userId) {
        UserProfile profile = getProfile(userId);
        if (StringUtils.hasText(dto.getNickname())) {
            profile.setNickname(dto.getNickname());
        }
        if (dto.getAvatarUrl() != null) {
            profile.setAvatarUrl(dto.getAvatarUrl());
        }
        if (dto.getBio() != null) {
            profile.setBio(dto.getBio());
        }
        userProfileMapper.updateById(profile);
    }

    /**
     * Updates mbti.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void updateMbti(UpdateMbtiDTO dto, Long userId) {
        UserProfile profile = getProfile(userId);
        LocalDateTime now = LocalDateTime.now();
        if (StringUtils.hasText(dto.getMbti()) && !dto.getMbti().equals(profile.getCurrentMbti())) {
            UserMbtiHistory active = historyMapper.selectOne(new LambdaQueryWrapper<UserMbtiHistory>()
                    .eq(UserMbtiHistory::getUserId, userId)
                    .isNull(UserMbtiHistory::getEndTime)
                    .last("limit 1"));
            if (active != null) {
                active.setEndTime(now);
                historyMapper.updateById(active);
            }
            UserMbtiHistory history = new UserMbtiHistory();
            history.setUserId(userId);
            history.setMbti(dto.getMbti());
            history.setVariant(dto.getVariant());
            history.setStartTime(now);
            history.setVisible(Boolean.FALSE.equals(dto.getHistoryVisible()) ? 0 : 1);
            historyMapper.insert(history);
            profile.setCurrentMbti(dto.getMbti());
            profile.setCurrentMbtiVariant(dto.getVariant());
        }
        if (dto.getMbtiVisible() != null) {
            profile.setMbtiVisible(dto.getMbtiVisible() ? 1 : 0);
        }
        if (dto.getHistoryVisible() != null) {
            profile.setMbtiHistoryVisible(dto.getHistoryVisible() ? 1 : 0);
        }
        userProfileMapper.updateById(profile);
    }

    /**
     * Returns mbti history.
     */
    @Override
    public List<MbtiHistoryVO> getMbtiHistory(Long targetUserId, Long currentUserId) {
        UserProfile profile = getProfile(targetUserId);
        boolean self = targetUserId.equals(currentUserId);
        if (!self && profile.getMbtiHistoryVisible() == 0) {
            return List.of();
        }
        return historyMapper.selectList(new LambdaQueryWrapper<UserMbtiHistory>()
                        .eq(UserMbtiHistory::getUserId, targetUserId)
                        .eq(!self, UserMbtiHistory::getVisible, 1)
                        .orderByDesc(UserMbtiHistory::getStartTime))
                .stream()
                .map(item -> {
                    MbtiHistoryVO vo = new MbtiHistoryVO();
                    vo.setMbti(item.getMbti());
                    vo.setVariant(item.getVariant());
                    vo.setStartTime(item.getStartTime());
                    vo.setEndTime(item.getEndTime());
                    return vo;
                })
                .toList();
    }

    /**
     * Returns user posts.
     */
    @Override
    public PageResult<PostCardVO> getUserPosts(Long targetUserId, Integer page, Integer size) {
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Post>()
                .eq(Post::getUserId, targetUserId)
                .eq(Post::getStatus, "PUBLISHED")
                .orderByDesc(Post::getPublishTime));
        return new PageResult<>(result.getRecords().stream().map(this::toPostCard).toList(), result.getTotal(), page, size);
    }

    /**
     * Returns user favorites.
     */
    @Override
    public PageResult<PostCardVO> getUserFavorites(Long targetUserId, Long currentUserId, Integer page, Integer size) {
        if (!targetUserId.equals(currentUserId)) {
            throw new BusinessException(403, "无权查看他人的收藏");
        }
        Page<Favorite> favoritePage = favoriteMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, targetUserId)
                .orderByDesc(Favorite::getCreateTime));
        List<PostCardVO> posts = favoritePage.getRecords().stream()
                .map(favorite -> postMapper.selectById(favorite.getPostId()))
                .filter(post -> post != null && "PUBLISHED".equals(post.getStatus()))
                .map(this::toPostCard)
                .toList();
        return new PageResult<>(posts, favoritePage.getTotal(), page, size);
    }

    /**
     * Returns profile.
     */
    private UserProfile getProfile(Long userId) {
        return userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId));
    }

    /**
     * Converts data to post card.
     */
    private PostCardVO toPostCard(Post post) {
        PostCardVO vo = new PostCardVO();
        vo.setId(post.getId());
        vo.setUserId(post.getUserId());
        vo.setCommunityId(post.getCommunityId());
        vo.setTitle(post.getTitle());
        vo.setCoverUrl(post.getCoverUrl());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setFavoriteCount(post.getFavoriteCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setPublishTime(post.getPublishTime());
        return vo;
    }
}
