package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.post.entity.Tag;
import com.lab16.module.post.mapper.TagMapper;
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
 * REST controller for admin tag operations.
 */
@RestController
@RequestMapping("/api/admin/tags")
public class AdminTagController {

    private final TagMapper tagMapper;

    public AdminTagController(TagMapper tagMapper) {
        this.tagMapper = tagMapper;
    }

    @GetMapping
    public Result<PageResult<Tag>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<Tag> result = tagMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Tag>()
                .like(StringUtils.hasText(keyword), Tag::getName, keyword)
                .orderByDesc(Tag::getUseCount));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<Tag> create(@RequestBody Tag tag) {
        if (tagMapper.selectCount(new LambdaQueryWrapper<Tag>().eq(Tag::getName, tag.getName())) > 0) {
            throw new BusinessException(409, "话题标签已存在");
        }
        tag.setId(null);
        tag.setUseCount(tag.getUseCount() == null ? 0 : tag.getUseCount());
        tag.setStatus(StringUtils.hasText(tag.getStatus()) ? tag.getStatus() : "ENABLED");
        tagMapper.insert(tag);
        return Result.success(tag);
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<Tag> update(@PathVariable Long id, @RequestBody Tag tag) {
        requireTag(id);
        tag.setId(id);
        tagMapper.updateById(tag);
        return Result.success(tagMapper.selectById(id));
    }

    /**
     * Handles the disable flow for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        Tag tag = requireTag(id);
        tag.setStatus("DISABLED");
        tagMapper.updateById(tag);
        return Result.success();
    }

    /**
     * Returns tag and fails when it is unavailable.
     */
    private Tag requireTag(Long id) {
        Tag tag = tagMapper.selectById(id);
        if (tag == null) {
            throw new BusinessException("话题标签不存在");
        }
        return tag;
    }
}
