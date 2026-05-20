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
 * 处理后台社区相关请求的控制器。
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
     * 查询后台社区详情。
     */
    @GetMapping("/{id}")
    public Result<Community> detail(@PathVariable Long id) {
        return Result.success(requireCommunity(id));
    }

    /**
     * 创建后台社区。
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
     * 更新。
     */
    @PutMapping("/{id}")
    public Result<Community> update(@PathVariable Long id, @RequestBody Community community) {
        requireCommunity(id);
        community.setId(id);
        communityMapper.updateById(community);
        return Result.success(communityMapper.selectById(id));
    }

    /**
     * 禁用目标数据。
     */
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        Community community = requireCommunity(id);
        community.setStatus("DISABLED");
        communityMapper.updateById(community);
        return Result.success();
    }

    /**
     * 获取社区，不存在时抛出异常。
     */
    private Community requireCommunity(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null) {
            throw new BusinessException("社区不存在");
        }
        return community;
    }
}