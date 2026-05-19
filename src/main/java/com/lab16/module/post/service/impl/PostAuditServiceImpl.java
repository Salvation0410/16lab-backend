package com.lab16.module.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.interaction.service.NotificationService;
import com.lab16.module.post.dto.AuditRejectDTO;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.entity.PostImage;
import com.lab16.module.post.entity.PostTag;
import com.lab16.module.post.entity.PostVersion;
import com.lab16.module.post.entity.PostVersionTag;
import com.lab16.module.post.entity.Tag;
import com.lab16.module.post.mapper.PostImageMapper;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.post.mapper.PostTagMapper;
import com.lab16.module.post.mapper.PostVersionMapper;
import com.lab16.module.post.mapper.PostVersionTagMapper;
import com.lab16.module.post.mapper.TagMapper;
import com.lab16.module.post.service.PostAuditService;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.time.LocalDateTime;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for post audit operations.
 */
@Service
public class PostAuditServiceImpl implements PostAuditService {

    private final PostVersionMapper versionMapper;
    private final PostMapper postMapper;
    private final PostImageMapper imageMapper;
    private final CommunityMapper communityMapper;
    private final UserProfileMapper userProfileMapper;
    private final PostTagMapper postTagMapper;
    private final PostVersionTagMapper versionTagMapper;
    private final TagMapper tagMapper;
    private final NotificationService notificationService;

    public PostAuditServiceImpl(
            PostVersionMapper versionMapper,
            PostMapper postMapper,
            PostImageMapper imageMapper,
            CommunityMapper communityMapper,
            UserProfileMapper userProfileMapper,
            PostTagMapper postTagMapper,
            PostVersionTagMapper versionTagMapper,
            TagMapper tagMapper,
            NotificationService notificationService) {
        this.versionMapper = versionMapper;
        this.postMapper = postMapper;
        this.imageMapper = imageMapper;
        this.communityMapper = communityMapper;
        this.userProfileMapper = userProfileMapper;
        this.postTagMapper = postTagMapper;
        this.versionTagMapper = versionTagMapper;
        this.tagMapper = tagMapper;
        this.notificationService = notificationService;
    }

    /**
     * Handles the pending flow.
     */
    @Override
    public PageResult<PostVersion> pending(Integer page, Integer size) {
        Page<PostVersion> result = versionMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<PostVersion>()
                .eq(PostVersion::getAuditStatus, "PENDING")
                .orderByAsc(PostVersion::getCreateTime));
        return new PageResult<>(result.getRecords(), result.getTotal(), page, size);
    }

    /**
     * Handles the approve flow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void approve(Long versionId, Long adminId) {
        PostVersion version = versionMapper.selectById(versionId);
        if (version == null || !"PENDING".equals(version.getAuditStatus())) {
            throw new BusinessException("待审核版本不存在");
        }
        version.setAuditStatus("APPROVED");
        version.setAuditorId(adminId);
        version.setAuditTime(LocalDateTime.now());
        versionMapper.updateById(version);

        Post post = postMapper.selectById(version.getPostId());
        boolean firstPublish = post.getPublishTime() == null;
        post.setCurrentVersionId(version.getId());
        post.setTitle(version.getTitle());
        post.setContent(version.getContent());
        post.setCoverUrl(imageMapper.selectList(new LambdaQueryWrapper<PostImage>()
                        .eq(PostImage::getVersionId, versionId)
                        .orderByAsc(PostImage::getSortOrder)
                        .last("limit 1"))
                .stream()
                .findFirst()
                .map(PostImage::getImageUrl)
                .orElse(null));
        post.setStatus("PUBLISHED");
        if (post.getPublishTime() == null) {
            post.setPublishTime(LocalDateTime.now());
        }
        postMapper.updateById(post);
        // 审核通过后才把草稿版本的标签同步到正式帖子，保证旧版本在审核期间继续展示。
        syncApprovedTags(post.getId(), version.getId());
        if (firstPublish) {
            incrementCommunityPostCount(post.getCommunityId());
            incrementUserPostCount(post.getUserId());
        }
        notificationService.create(post.getUserId(), "AUDIT", "帖子审核通过",
                "你的帖子《" + safeTitle(post.getTitle()) + "》已审核通过", "POST", post.getId());
    }

    /**
     * Handles the reject flow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void reject(Long versionId, AuditRejectDTO dto, Long adminId) {
        PostVersion version = versionMapper.selectById(versionId);
        if (version == null || !"PENDING".equals(version.getAuditStatus())) {
            throw new BusinessException("待审核版本不存在");
        }
        version.setAuditStatus("REJECTED");
        version.setRejectReason(dto.getRejectReason());
        version.setAuditorId(adminId);
        version.setAuditTime(LocalDateTime.now());
        versionMapper.updateById(version);
        notificationService.create(version.getUserId(), "AUDIT", "帖子审核未通过",
                "你的帖子《" + safeTitle(version.getTitle()) + "》审核未通过：" + emptyReason(dto.getRejectReason()),
                "POST", version.getPostId());
    }

    /**
     * Increments community post count.
     */
    private void incrementCommunityPostCount(Long communityId) {
        Community community = communityMapper.selectById(communityId);
        if (community != null) {
            community.setPostCount(community.getPostCount() + 1);
            communityMapper.updateById(community);
        }
    }

    /**
     * Increments user post count.
     */
    private void incrementUserPostCount(Long userId) {
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId));
        if (profile != null) {
            profile.setPostCount(profile.getPostCount() + 1);
            userProfileMapper.updateById(profile);
        }
    }

    /**
     * Handles the sync approved tags flow.
     */
    private void syncApprovedTags(Long postId, Long versionId) {
        postTagMapper.delete(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId));
        versionTagMapper.selectList(new LambdaQueryWrapper<PostVersionTag>().eq(PostVersionTag::getVersionId, versionId))
                .forEach(versionTag -> {
                    PostTag postTag = new PostTag();
                    postTag.setPostId(postId);
                    postTag.setTagId(versionTag.getTagId());
                    postTagMapper.insert(postTag);
                    Tag tag = tagMapper.selectById(versionTag.getTagId());
                    if (tag != null) {
                        tag.setUseCount(tag.getUseCount() + 1);
                        tagMapper.updateById(tag);
                    }
                });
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

    /**
     * Handles the empty reason flow.
     */
    private String emptyReason(String reason) {
        if (reason == null || reason.isBlank()) {
            return "请修改后重新提交";
        }
        return reason;
    }
}
