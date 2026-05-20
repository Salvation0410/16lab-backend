package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.admin.vo.AdminPostVO;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.entity.PostTag;
import com.lab16.module.post.entity.PostVersion;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.post.mapper.PostTagMapper;
import com.lab16.module.post.mapper.PostVersionMapper;
import com.lab16.module.post.entity.Tag;
import com.lab16.module.post.mapper.TagMapper;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理后台帖子相关请求的控制器。
 */
@RestController
@RequestMapping("/api/admin/posts")
public class AdminPostController {

    private final PostMapper postMapper;
    private final PostVersionMapper postVersionMapper;
    private final CommunityMapper communityMapper;
    private final UserProfileMapper userProfileMapper;
    private final PostTagMapper postTagMapper;
    private final TagMapper tagMapper;

    public AdminPostController(
            PostMapper postMapper,
            PostVersionMapper postVersionMapper,
            CommunityMapper communityMapper,
            UserProfileMapper userProfileMapper,
            PostTagMapper postTagMapper,
            TagMapper tagMapper) {
        this.postMapper = postMapper;
        this.postVersionMapper = postVersionMapper;
        this.communityMapper = communityMapper;
        this.userProfileMapper = userProfileMapper;
        this.postTagMapper = postTagMapper;
        this.tagMapper = tagMapper;
    }

    @GetMapping
    public Result<PageResult<AdminPostVO>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String status,
            @RequestParam(required = false) Long communityId,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String auditStatus,
            @RequestParam(required = false) String startDate,
            @RequestParam(required = false) String endDate,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        List<Long> postIdsByAuditStatus = null;
        if (StringUtils.hasText(auditStatus)) {
            postIdsByAuditStatus = postVersionMapper.selectList(new LambdaQueryWrapper<PostVersion>()
                            .eq(PostVersion::getAuditStatus, auditStatus))
                    .stream()
                    .map(PostVersion::getPostId)
                    .distinct()
                    .toList();
            if (postIdsByAuditStatus.isEmpty()) {
                return Result.success(PageResult.empty(page, size));
            }
        }
        List<Long> finalPostIdsByAuditStatus = postIdsByAuditStatus;
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(StringUtils.hasText(status), Post::getStatus, status)
                .eq(communityId != null, Post::getCommunityId, communityId)
                .eq(userId != null, Post::getUserId, userId)
                .in(finalPostIdsByAuditStatus != null, Post::getId, finalPostIdsByAuditStatus)
                .ge(StringUtils.hasText(startDate), Post::getCreateTime, parseStart(startDate))
                .le(StringUtils.hasText(endDate), Post::getCreateTime, parseEnd(endDate))
                .and(StringUtils.hasText(keyword), keywordWrapper -> keywordWrapper
                        .like(Post::getTitle, keyword)
                        .or()
                        .like(Post::getContent, keyword))
                .orderByDesc(Post::getCreateTime);
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), wrapper);
        return Result.success(new PageResult<>(result.getRecords().stream().map(this::toVO).toList(), result.getTotal(), page, size));
    }

    /**
     * 查询后台帖子详情。
     */
    @GetMapping("/{id}")
    public Result<AdminPostVO> detail(@PathVariable Long id) {
        return Result.success(toVO(requirePost(id)));
    }

    @GetMapping("/{id}/versions")
    public Result<PageResult<PostVersion>> versions(
            @PathVariable Long id,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        requirePost(id);
        Page<PostVersion> result = postVersionMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<PostVersion>()
                .eq(PostVersion::getPostId, id)
                .orderByDesc(PostVersion::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * 隐藏目标数据。
     */
    @PutMapping("/{id}/hide")
    public Result<Void> hide(@PathVariable Long id) {
        Post post = requirePost(id);
        changePostStatus(post, "HIDDEN");
        return Result.success();
    }

    /**
     * 恢复目标数据。
     */
    @PutMapping("/{id}/restore")
    public Result<Void> restore(@PathVariable Long id) {
        Post post = requirePost(id);
        changePostStatus(post, "PUBLISHED");
        return Result.success();
    }

    /**
     * 删除后台帖子。
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        Post post = requirePost(id);
        changePostStatus(post, "DELETED");
        return Result.success();
    }

    /**
     * 获取帖子，不存在时抛出异常。
     */
    private Post requirePost(Long id) {
        Post post = postMapper.selectById(id);
        if (post == null) {
            throw new BusinessException("帖子不存在");
        }
        return post;
    }

    /**
     * 转换为视图对象。
     */
    private AdminPostVO toVO(Post post) {
        AdminPostVO vo = new AdminPostVO();
        vo.setId(post.getId());
        vo.setUserId(post.getUserId());
        vo.setCommunityId(post.getCommunityId());
        vo.setCurrentVersionId(post.getCurrentVersionId());
        vo.setTitle(post.getTitle());
        vo.setContent(post.getContent());
        vo.setCoverUrl(post.getCoverUrl());
        vo.setStatus(post.getStatus());
        vo.setViewCount(post.getViewCount());
        vo.setLikeCount(post.getLikeCount());
        vo.setFavoriteCount(post.getFavoriteCount());
        vo.setCommentCount(post.getCommentCount());
        vo.setPublishTime(post.getPublishTime());
        vo.setCreateTime(post.getCreateTime());
        vo.setUpdateTime(post.getUpdateTime());
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, post.getUserId()));
        if (profile != null) {
            vo.setAuthorNickname(profile.getNickname());
            vo.setAuthorAvatarUrl(profile.getAvatarUrl());
        }
        Community community = communityMapper.selectById(post.getCommunityId());
        if (community != null) {
            vo.setCommunityName(community.getName());
        }
        vo.setTags(postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, post.getId()))
                .stream()
                .map(relation -> tagMapper.selectById(relation.getTagId()))
                .filter(tag -> tag != null && "ENABLED".equals(tag.getStatus()))
                .map(Tag::getName)
                .toList());
        return vo;
    }

    /**
     * 解析开始时间。
     */
    private LocalDateTime parseStart(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).atStartOfDay() : null;
    }

    /**
     * 解析结束时间。
     */
    private LocalDateTime parseEnd(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).plusDays(1).atStartOfDay().minusNanos(1) : null;
    }

    /**
     * 变更帖子状态。
     */
    private void changePostStatus(Post post, String newStatus) {
        String oldStatus = post.getStatus();
        if (newStatus.equals(oldStatus)) {
            return;
        }
        post.setStatus(newStatus);
        postMapper.updateById(post);
        if ("PUBLISHED".equals(oldStatus) && !"PUBLISHED".equals(newStatus)) {
            adjustPublishedCounters(post, -1);
        } else if (!"PUBLISHED".equals(oldStatus) && "PUBLISHED".equals(newStatus)) {
            adjustPublishedCounters(post, 1);
        }
    }

    /**
     * 调整已发布统计数量。
     */
    private void adjustPublishedCounters(Post post, int delta) {
        Community community = communityMapper.selectById(post.getCommunityId());
        if (community != null) {
            community.setPostCount(Math.max(community.getPostCount() + delta, 0));
            communityMapper.updateById(community);
        }
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, post.getUserId()));
        if (profile != null) {
            profile.setPostCount(Math.max(profile.getPostCount() + delta, 0));
            userProfileMapper.updateById(profile);
        }
        for (PostTag relation : postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, post.getId()))) {
            Tag tag = tagMapper.selectById(relation.getTagId());
            if (tag != null) {
                tag.setUseCount(Math.max(tag.getUseCount() + delta, 0));
                tagMapper.updateById(tag);
            }
        }
    }
}