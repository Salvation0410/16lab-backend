package com.lab16.module.search.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.personality.entity.PersonalityType;
import com.lab16.module.personality.mapper.PersonalityTypeMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.post.mapper.TagMapper;
import com.lab16.module.post.entity.Tag;
import com.lab16.module.search.service.SearchService;
import com.lab16.module.search.vo.SearchPostVO;
import com.lab16.module.search.vo.SearchUserVO;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.util.Map;
import org.springframework.stereotype.Service;

/**
 * Service implementation for search operations.
 */
@Service
public class SearchServiceImpl implements SearchService {

    private final PostMapper postMapper;
    private final UserMapper userMapper;
    private final CommunityMapper communityMapper;
    private final TagMapper tagMapper;
    private final PersonalityTypeMapper personalityTypeMapper;
    private final UserProfileMapper userProfileMapper;

    public SearchServiceImpl(PostMapper postMapper, UserMapper userMapper, CommunityMapper communityMapper, TagMapper tagMapper, PersonalityTypeMapper personalityTypeMapper, UserProfileMapper userProfileMapper) {
        this.postMapper = postMapper;
        this.userMapper = userMapper;
        this.communityMapper = communityMapper;
        this.tagMapper = tagMapper;
        this.personalityTypeMapper = personalityTypeMapper;
        this.userProfileMapper = userProfileMapper;
    }

    /**
     * Handles the search flow.
     */
    @Override
    public Map<String, Object> search(String keyword) {
        return Map.of(
                "posts", postMapper.selectList(new LambdaQueryWrapper<Post>().eq(Post::getStatus, "PUBLISHED").and(w -> w.like(Post::getTitle, keyword).or().like(Post::getContent, keyword)).last("limit 10"))
                        .stream()
                        .map(this::toPostVO)
                        .toList(),
                "users", userMapper.selectList(new LambdaQueryWrapper<User>().like(User::getUsername, keyword).last("limit 10"))
                        .stream()
                        .map(this::toUserVO)
                        .toList(),
                "communities", communityMapper.selectList(new LambdaQueryWrapper<Community>().eq(Community::getStatus, "ENABLED").like(Community::getName, keyword).last("limit 10")),
                "tags", tagMapper.selectList(new LambdaQueryWrapper<Tag>().eq(Tag::getStatus, "ENABLED").like(Tag::getName, keyword).last("limit 10")),
                "personalities", personalityTypeMapper.selectList(new LambdaQueryWrapper<PersonalityType>().eq(PersonalityType::getStatus, "ENABLED").and(w -> w.like(PersonalityType::getCode, keyword).or().like(PersonalityType::getNameCn, keyword)).last("limit 10")));
    }

    /**
     * Converts data to post vo.
     */
    private SearchPostVO toPostVO(Post post) {
        SearchPostVO vo = new SearchPostVO();
        vo.setId(post.getId());
        vo.setUserId(post.getUserId());
        vo.setCommunityId(post.getCommunityId());
        vo.setTitle(post.getTitle());
        vo.setCoverUrl(post.getCoverUrl());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setPublishTime(post.getPublishTime());
        return vo;
    }

    /**
     * Converts data to user vo.
     */
    private SearchUserVO toUserVO(User user) {
        SearchUserVO vo = new SearchUserVO();
        vo.setId(user.getId());
        vo.setUsername(user.getUsername());
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, user.getId()));
        if (profile != null) {
            vo.setNickname(profile.getNickname());
            vo.setAvatarUrl(profile.getAvatarUrl());
            boolean mbtiVisible = profile.getMbtiVisible() != null && profile.getMbtiVisible() == 1;
            vo.setMbtiVisible(mbtiVisible);
            vo.setCurrentMbti(mbtiVisible ? profile.getCurrentMbti() : null);
        }
        return vo;
    }
}
