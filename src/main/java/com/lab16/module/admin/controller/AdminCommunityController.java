package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import org.springframework.util.StringUtils;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin community operations.
 */
@RestController
@RequestMapping("/api/admin/communities")
public class AdminCommunityController {

    private final CommunityMapper communityMapper;

    public AdminCommunityController(CommunityMapper communityMapper) {
        this.communityMapper = communityMapper;
    }

    @GetMapping
    public Result<PageResult<Community>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Community> result = communityMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Community>()
                .eq(StringUtils.hasText(type), Community::getType, type)
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(Community::getName, keyword)
                        .or()
                        .like(Community::getCode, keyword))
                .orderByAsc(Community::getSortOrder)
                .orderByDesc(Community::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{id}")
    public Result<Community> detail(@PathVariable Long id) {
        return Result.success(requireCommunity(id));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<Community> create(@RequestBody Community community) {
        if (communityMapper.selectCount(new LambdaQueryWrapper<Community>().eq(Community::getCode, community.getCode())) > 0) {
            throw new BusinessException(409, "社区编码已存在");
        }
        community.setId(null);
        community.setStatus(StringUtils.hasText(community.getStatus()) ? community.getStatus() : "ENABLED");
        community.setPostCount(community.getPostCount() == null ? 0 : community.getPostCount());
        community.setFollowCount(community.getFollowCount() == null ? 0 : community.getFollowCount());
        community.setSortOrder(community.getSortOrder() == null ? 0 : community.getSortOrder());
        communityMapper.insert(community);
        return Result.success(community);
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<Community> update(@PathVariable Long id, @RequestBody Community community) {
        requireCommunity(id);
        community.setId(id);
        communityMapper.updateById(community);
        return Result.success(communityMapper.selectById(id));
    }

    /**
     * Handles the disable flow for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        Community community = requireCommunity(id);
        community.setStatus("DISABLED");
        communityMapper.updateById(community);
        return Result.success();
    }

    /**
     * Returns community and fails when it is unavailable.
     */
    private Community requireCommunity(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BusinessException("社区不存在");
        }
        return community;
    }
}
