package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.personality.entity.PersonalityType;
import com.lab16.module.personality.mapper.PersonalityTypeMapper;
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
 * REST controller for admin personality operations.
 */
@RestController
@RequestMapping("/api/admin/personalities")
public class AdminPersonalityController {

    private final PersonalityTypeMapper personalityTypeMapper;

    public AdminPersonalityController(PersonalityTypeMapper personalityTypeMapper) {
        this.personalityTypeMapper = personalityTypeMapper;
    }

    @GetMapping
    public Result<PageResult<PersonalityType>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<PersonalityType> result = personalityTypeMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<PersonalityType>()
                .and(StringUtils.hasText(keyword), wrapper -> wrapper
                        .like(PersonalityType::getCode, keyword)
                        .or()
                        .like(PersonalityType::getNameCn, keyword))
                .orderByAsc(PersonalityType::getSortOrder));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{id}")
    public Result<PersonalityType> detail(@PathVariable Long id) {
        return Result.success(requirePersonality(id));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<PersonalityType> create(@RequestBody PersonalityType personality) {
        if (personalityTypeMapper.selectCount(new LambdaQueryWrapper<PersonalityType>().eq(PersonalityType::getCode, personality.getCode())) > 0) {
            throw new BusinessException(409, "人格编码已存在");
        }
        personality.setId(null);
        personality.setStatus(StringUtils.hasText(personality.getStatus()) ? personality.getStatus() : "ENABLED");
        personality.setSortOrder(personality.getSortOrder() == null ? 0 : personality.getSortOrder());
        personalityTypeMapper.insert(personality);
        return Result.success(personality);
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<PersonalityType> update(@PathVariable Long id, @RequestBody PersonalityType personality) {
        requirePersonality(id);
        personality.setId(id);
        personalityTypeMapper.updateById(personality);
        return Result.success(personalityTypeMapper.selectById(id));
    }

    /**
     * Handles the disable flow for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        PersonalityType personality = requirePersonality(id);
        personality.setStatus("DISABLED");
        personalityTypeMapper.updateById(personality);
        return Result.success();
    }

    /**
     * Returns personality and fails when it is unavailable.
     */
    private PersonalityType requirePersonality(Long id) {
        PersonalityType personality = personalityTypeMapper.selectById(id);
        if (personality == null) {
            throw new BusinessException("人格类型不存在");
        }
        return personality;
    }
}
