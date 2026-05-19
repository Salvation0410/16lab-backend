package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.personality.entity.PersonalityVariant;
import com.lab16.module.personality.mapper.PersonalityVariantMapper;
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
 * REST controller for admin personality variant operations.
 */
@RestController
@RequestMapping("/api/admin/personality-variants")
public class AdminPersonalityVariantController {

    private final PersonalityVariantMapper variantMapper;

    public AdminPersonalityVariantController(PersonalityVariantMapper variantMapper) {
        this.variantMapper = variantMapper;
    }

    @GetMapping
    public Result<PageResult<PersonalityVariant>> page(
            @RequestParam(required = false) Long personalityId,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<PersonalityVariant> result = variantMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<PersonalityVariant>()
                .eq(personalityId != null, PersonalityVariant::getPersonalityId, personalityId)
                .orderByAsc(PersonalityVariant::getPersonalityId)
                .orderByAsc(PersonalityVariant::getVariant));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{id}")
    public Result<PersonalityVariant> detail(@PathVariable Long id) {
        return Result.success(requireVariant(id));
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<PersonalityVariant> create(@RequestBody PersonalityVariant variant) {
        if (variantMapper.selectCount(new LambdaQueryWrapper<PersonalityVariant>().eq(PersonalityVariant::getCode, variant.getCode())) > 0) {
            throw new BusinessException(409, "人格细分编码已存在");
        }
        variant.setId(null);
        variant.setStatus(StringUtils.hasText(variant.getStatus()) ? variant.getStatus() : "ENABLED");
        variantMapper.insert(variant);
        return Result.success(variant);
    }

    /**
     * Updates the requested resource for the API request.
     */
    @PutMapping("/{id}")
    public Result<PersonalityVariant> update(@PathVariable Long id, @RequestBody PersonalityVariant variant) {
        requireVariant(id);
        variant.setId(id);
        variantMapper.updateById(variant);
        return Result.success(variantMapper.selectById(id));
    }

    /**
     * Handles the disable flow for the API request.
     */
    @DeleteMapping("/{id}")
    public Result<Void> disable(@PathVariable Long id) {
        PersonalityVariant variant = requireVariant(id);
        variant.setStatus("DISABLED");
        variantMapper.updateById(variant);
        return Result.success();
    }

    /**
     * Returns variant and fails when it is unavailable.
     */
    private PersonalityVariant requireVariant(Long id) {
        PersonalityVariant variant = variantMapper.selectById(id);
        if (variant == null) {
            throw new BusinessException("人格细分不存在");
        }
        return variant;
    }
}
