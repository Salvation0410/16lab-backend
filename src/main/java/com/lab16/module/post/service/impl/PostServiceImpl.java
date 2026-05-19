package com.lab16.module.post.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.interaction.entity.Favorite;
import com.lab16.module.interaction.entity.Follow;
import com.lab16.module.interaction.entity.LikeRecord;
import com.lab16.module.interaction.mapper.FavoriteMapper;
import com.lab16.module.interaction.mapper.FollowMapper;
import com.lab16.module.interaction.mapper.LikeRecordMapper;
import com.lab16.module.post.dto.CreatePostDTO;
import com.lab16.module.post.dto.UpdatePostDTO;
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
import com.lab16.module.post.service.PostService;
import com.lab16.module.post.vo.PostCardVO;
import com.lab16.module.post.vo.PostDetailVO;
import com.lab16.module.post.vo.PostSubmitVO;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import org.springframework.dao.DuplicateKeyException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

/**
 * Service implementation for post operations.
 */
@Service
public class PostServiceImpl implements PostService {

    private final PostMapper postMapper;
    private final PostVersionMapper versionMapper;
    private final PostImageMapper imageMapper;
    private final TagMapper tagMapper;
    private final PostTagMapper postTagMapper;
    private final PostVersionTagMapper versionTagMapper;
    private final LikeRecordMapper likeMapper;
    private final FavoriteMapper favoriteMapper;
    private final FollowMapper followMapper;
    private final CommunityMapper communityMapper;
    private final UserProfileMapper userProfileMapper;

    public PostServiceImpl(
            PostMapper postMapper,
            PostVersionMapper versionMapper,
            PostImageMapper imageMapper,
            TagMapper tagMapper,
            PostTagMapper postTagMapper,
            PostVersionTagMapper versionTagMapper,
            LikeRecordMapper likeMapper,
            FavoriteMapper favoriteMapper,
            FollowMapper followMapper,
            CommunityMapper communityMapper,
            UserProfileMapper userProfileMapper) {
        this.postMapper = postMapper;
        this.versionMapper = versionMapper;
        this.imageMapper = imageMapper;
        this.tagMapper = tagMapper;
        this.postTagMapper = postTagMapper;
        this.versionTagMapper = versionTagMapper;
        this.likeMapper = likeMapper;
        this.favoriteMapper = favoriteMapper;
        this.followMapper = followMapper;
        this.communityMapper = communityMapper;
        this.userProfileMapper = userProfileMapper;
    }

    /**
     * Handles the hot posts flow.
     */
    @Override
    public PageResult<PostCardVO> hotPosts(Integer page, Integer size) {
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, "PUBLISHED")
                .orderByDesc(Post::getHotScore)
                .orderByDesc(Post::getPublishTime));
        return new PageResult<>(result.getRecords().stream().map(this::toCard).toList(), result.getTotal(), page, size);
    }

    /**
     * Handles the following posts flow.
     */
    @Override
    public PageResult<PostCardVO> followingPosts(Long userId, Integer page, Integer size) {
        List<Long> followingIds = followMapper.selectList(new LambdaQueryWrapper<Follow>().eq(Follow::getFollowerId, userId))
                .stream()
                .map(Follow::getFollowingId)
                .toList();
        if (followingIds.isEmpty()) {
            return PageResult.empty(page, size);
        }
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, "PUBLISHED")
                .in(Post::getUserId, followingIds)
                .orderByDesc(Post::getPublishTime));
        return new PageResult<>(result.getRecords().stream().map(this::toCard).toList(), result.getTotal(), page, size);
    }

    /**
     * Handles the tag posts flow.
     */
    @Override
    public PageResult<PostCardVO> tagPosts(String tagName, Integer page, Integer size) {
        Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>()
                .eq(Tag::getName, tagName)
                .eq(Tag::getStatus, "ENABLED")
                .last("limit 1"));
        if (tag == null) {
            return PageResult.empty(page, size);
        }
        List<Long> postIds = postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().eq(PostTag::getTagId, tag.getId()))
                .stream()
                .map(PostTag::getPostId)
                .toList();
        if (postIds.isEmpty()) {
            return PageResult.empty(page, size);
        }
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Post>()
                .eq(Post::getStatus, "PUBLISHED")
                .in(Post::getId, postIds)
                .orderByDesc(Post::getPublishTime));
        return new PageResult<>(result.getRecords().stream().map(this::toCard).toList(), result.getTotal(), page, size);
    }

    /**
     * Handles the community posts flow.
     */
    @Override
    public PageResult<PostCardVO> communityPosts(Long communityId, String sort, Integer page, Integer size) {
        LambdaQueryWrapper<Post> wrapper = new LambdaQueryWrapper<Post>()
                .eq(Post::getCommunityId, communityId)
                .eq(Post::getStatus, "PUBLISHED");
        if ("latest".equals(sort)) {
            wrapper.orderByDesc(Post::getPublishTime);
        } else {
            wrapper.orderByDesc(Post::getHotScore);
        }
        Page<Post> result = postMapper.selectPage(new Page<>(page, size), wrapper);
        return new PageResult<>(result.getRecords().stream().map(this::toCard).toList(), result.getTotal(), page, size);
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @Override
    public PostDetailVO detail(Long id, Long currentUserId) {
        Post post = postMapper.selectById(id);
        if (post == null || !"PUBLISHED".equals(post.getStatus())) {
            throw new BusinessException("帖子不存在");
        }
        PostDetailVO vo = new PostDetailVO();
        fillCard(vo, post);
        vo.setContent(post.getContent());
        List<PostImage> images = imageMapper.selectList(new LambdaQueryWrapper<PostImage>()
                .eq(PostImage::getVersionId, post.getCurrentVersionId())
                .orderByAsc(PostImage::getSortOrder));
        vo.setImages(images.stream().map(this::toImageItem).toList());
        vo.setImageUrls(images.stream().map(PostImage::getImageUrl).toList());
        vo.setTags(listCurrentTagNames(post.getId()));
        vo.setTagItems(listCurrentTagItems(post.getId()));
        vo.setAuthor(buildAuthor(post.getUserId()));
        vo.setCommunity(buildCommunity(post.getCommunityId()));
        vo.setLiked(currentUserId != null && likeMapper.selectCount(new LambdaQueryWrapper<LikeRecord>()
                .eq(LikeRecord::getUserId, currentUserId)
                .eq(LikeRecord::getTargetType, "POST")
                .eq(LikeRecord::getTargetId, id)) > 0);
        vo.setFavorited(currentUserId != null && favoriteMapper.selectCount(new LambdaQueryWrapper<Favorite>()
                .eq(Favorite::getUserId, currentUserId)
                .eq(Favorite::getPostId, id)) > 0);
        return vo;
    }

    /**
     * Creates the requested resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostSubmitVO create(CreatePostDTO dto, Long userId) {
        Post post = new Post();
        post.setUserId(userId);
        post.setCommunityId(dto.getCommunityId());
        post.setTitle(dto.getTitle());
        post.setContent(dto.getContent());
        post.setCoverUrl(dto.getImageUrls() == null || dto.getImageUrls().isEmpty() ? null : dto.getImageUrls().get(0));
        post.setStatus("PENDING");
        post.setViewCount(0);
        post.setLikeCount(0);
        post.setFavoriteCount(0);
        post.setCommentCount(0);
        post.setHotScore(BigDecimal.ZERO);
        postMapper.insert(post);

        PostVersion version = createVersion(post.getId(), userId, dto.getCommunityId(), 1, "CREATE", dto.getTitle(), dto.getContent());
        saveImages(version.getId(), dto.getImageUrls());
        saveVersionTags(version.getId(), dto.getTags());
        return new PostSubmitVO(post.getId(), version.getId(), "PENDING");
    }

    /**
     * Updates the requested resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public PostSubmitVO edit(Long id, UpdatePostDTO dto, Long userId) {
        Post post = postMapper.selectById(id);
        if (post == null || !post.getUserId().equals(userId)) {
            throw new BusinessException("无权编辑该帖子");
        }
        long versionCount = versionMapper.selectCount(new LambdaQueryWrapper<PostVersion>().eq(PostVersion::getPostId, id));
        PostVersion version = createVersion(id, userId, post.getCommunityId(), (int) versionCount + 1, "EDIT", dto.getTitle(), dto.getContent());
        saveImages(version.getId(), dto.getImageUrls());
        saveVersionTags(version.getId(), dto.getTags());
        return new PostSubmitVO(id, version.getId(), "PENDING");
    }

    /**
     * Increases view.
     */
    @Override
    public void increaseView(Long id) {
        Post post = postMapper.selectById(id);
        if (post != null) {
            post.setViewCount(post.getViewCount() + 1);
            post.setHotScore(BigDecimal.valueOf(post.getViewCount() + post.getLikeCount() * 3L));
            postMapper.updateById(post);
        }
    }

    /**
     * Deletes the requested resource.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public void delete(Long id, Long userId) {
        Post post = postMapper.selectById(id);
        if (post == null || !post.getUserId().equals(userId)) {
            throw new BusinessException("无权删除该帖子");
        }
        changePostStatus(post, "DELETED");
    }

    /**
     * Creates version.
     */
    private PostVersion createVersion(Long postId, Long userId, Long communityId, Integer versionNo, String type, String title, String content) {
        PostVersion version = new PostVersion();
        version.setPostId(postId);
        version.setUserId(userId);
        version.setCommunityId(communityId);
        version.setVersionNo(versionNo);
        version.setVersionType(type);
        version.setTitle(title);
        version.setContent(content);
        version.setAuditStatus("PENDING");
        versionMapper.insert(version);
        return version;
    }

    /**
     * Persists images.
     */
    private void saveImages(Long versionId, List<String> imageUrls) {
        if (imageUrls == null) {
            return;
        }
        for (int i = 0; i < imageUrls.size(); i++) {
            PostImage image = new PostImage();
            image.setVersionId(versionId);
            image.setImageUrl(imageUrls.get(i));
            image.setSortOrder(i);
            imageMapper.insert(image);
        }
    }

    /**
     * Persists version tags.
     */
    private void saveVersionTags(Long versionId, List<String> tagNames) {
        if (tagNames == null) {
            return;
        }
        tagNames.stream()
                .filter(StringUtils::hasText)
                .map(String::trim)
                .distinct()
                .limit(10)
                .forEach(tagName -> {
                    Long tagId = findOrCreateTag(tagName);
                    PostVersionTag relation = new PostVersionTag();
                    relation.setVersionId(versionId);
                    relation.setTagId(tagId);
                    try {
                        versionTagMapper.insert(relation);
                    } catch (DuplicateKeyException ignored) {
                    }
                });
    }

    /**
     * Handles the find or create tag flow.
     */
    private Long findOrCreateTag(String tagName) {
        Tag tag = tagMapper.selectOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, tagName).last("limit 1"));
        if (tag != null) {
            return tag.getId();
        }
        Tag newTag = new Tag();
        newTag.setName(tagName);
        newTag.setUseCount(0);
        newTag.setStatus("ENABLED");
        try {
            tagMapper.insert(newTag);
            return newTag.getId();
        } catch (DuplicateKeyException ignored) {
            return tagMapper.selectOne(new LambdaQueryWrapper<Tag>().eq(Tag::getName, tagName).last("limit 1")).getId();
        }
    }

    /**
     * Lists current tag names.
     */
    private List<String> listCurrentTagNames(Long postId) {
        return listCurrentTags(postId)
                .stream()
                .map(Tag::getName)
                .toList();
    }

    private List<PostDetailVO.TagItemVO> listCurrentTagItems(Long postId) {
        return listCurrentTags(postId)
                .stream()
                .map(tag -> {
                    PostDetailVO.TagItemVO vo = new PostDetailVO.TagItemVO();
                    vo.setId(tag.getId());
                    vo.setName(tag.getName());
                    vo.setUseCount(tag.getUseCount());
                    return vo;
                })
                .toList();
    }

    /**
     * Lists current tags.
     */
    private List<Tag> listCurrentTags(Long postId) {
        return postTagMapper.selectList(new LambdaQueryWrapper<PostTag>().eq(PostTag::getPostId, postId))
                .stream()
                .map(relation -> tagMapper.selectById(relation.getTagId()))
                .filter(tag -> tag != null && "ENABLED".equals(tag.getStatus()))
                .toList();
    }

    private PostDetailVO.ImageItemVO toImageItem(PostImage image) {
        PostDetailVO.ImageItemVO vo = new PostDetailVO.ImageItemVO();
        vo.setId(image.getId());
        vo.setUrl(image.getImageUrl());
        vo.setSortOrder(image.getSortOrder());
        return vo;
    }

    private PostDetailVO.AuthorVO buildAuthor(Long userId) {
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, userId));
        PostDetailVO.AuthorVO vo = new PostDetailVO.AuthorVO();
        vo.setUserId(userId);
        if (profile != null) {
            vo.setNickname(profile.getNickname());
            vo.setAvatarUrl(profile.getAvatarUrl());
            boolean visible = profile.getMbtiVisible() != null && profile.getMbtiVisible() == 1;
            vo.setMbtiVisible(visible);
            vo.setCurrentMbti(visible ? profile.getCurrentMbti() : null);
        }
        return vo;
    }

    private PostDetailVO.CommunityVO buildCommunity(Long communityId) {
        Community community = communityMapper.selectById(communityId);
        if (community == null) {
            return null;
        }
        PostDetailVO.CommunityVO vo = new PostDetailVO.CommunityVO();
        vo.setId(community.getId());
        vo.setName(community.getName());
        vo.setCode(community.getCode());
        vo.setType(community.getType());
        return vo;
    }

    /**
     * Converts data to card.
     */
    private PostCardVO toCard(Post post) {
        PostCardVO vo = new PostCardVO();
        fillCard(vo, post);
        return vo;
    }

    /**
     * Fills card.
     */
    private void fillCard(PostCardVO vo, Post post) {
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
    }

    /**
     * Handles the change post status flow.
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
     * Handles the adjust published counters flow.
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
