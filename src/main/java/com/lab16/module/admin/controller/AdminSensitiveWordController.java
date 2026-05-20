package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.comment.entity.SensitiveWord;
import com.lab16.module.comment.mapper.SensitiveWordMapper;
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
 * 处理后台敏感词相关请求的控制器。
 */
@RestController
@RequestMapping("/api/admin/sensitive-words")
public class AdminSensitiveWordController {

    private final SensitiveWordMapper sensitiveWordMapper;

    public AdminSensitiveWordController(SensitiveWordMapper sensitiveWordMapper) {
        this.sensitiveWordMapper = sensitiveWordMapper;
    }

    @GetMapping
    public Result<PageResult<SensitiveWord>> page(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<SensitiveWord> result = sensitiveWordMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<SensitiveWord>()
                .like(StringUtils.hasText(keyword), SensitiveWord::getWord, keyword)
                .orderByDesc(SensitiveWord::getCreateTime));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * 创建后台敏感词。
     */
    @PostMapping
    public Result<SensitiveWord> create(@RequestBody SensitiveWord word) {
        if (sensitiveWordMapper.selectCount(new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getWord, word.getWord())) > 0) {
            throw new BusinessException(409, "敏感词已存在");
        }
        word.setId(null);
        word.setLevel(StringUtils.hasText(word.getLevel()) ? word.getLevel() : "NORMAL");
        word.setStatus(StringUtils.hasText(word.getStatus()) ? word.getStatus() : "ENABLED");
        sensitiveWordMapper.insert(word);
        return Result.success(word);
    }

    /**
     * 更新。
     */
    @PutMapping("/{id}")
    public Result<SensitiveWord> update(@PathVariable Long id, @RequestBody SensitiveWord word) {
        requireWord(id);
        word.setId(id);
        sensitiveWordMapper.updateById(word);
        return Result.success(sensitiveWordMapper.selectById(id));
    }

    /**
     * 删除后台敏感词。
     */
    @DeleteMapping("/{id}")
    public Result<Void> delete(@PathVariable Long id) {
        requireWord(id);
        sensitiveWordMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取词，不存在时抛出异常。
     */
    private SensitiveWord requireWord(Long id) {
        SensitiveWord word = sensitiveWordMapper.selectById(id);
        if (word == null) {
            throw new BusinessException("敏感词不存在");
        }
        return word;
    }
}