package com.lab16.module.admin.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.mbti.entity.MbtiOption;
import com.lab16.module.mbti.entity.MbtiQuestion;
import com.lab16.module.mbti.mapper.MbtiOptionMapper;
import com.lab16.module.mbti.mapper.MbtiQuestionMapper;
import java.util.List;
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
 * 处理后台 MBTI 题目相关请求的控制器。
 */
@RestController
@RequestMapping("/api/admin/mbti")
public class AdminMbtiQuestionController {

    private final MbtiQuestionMapper questionMapper;
    private final MbtiOptionMapper optionMapper;

    public AdminMbtiQuestionController(MbtiQuestionMapper questionMapper, MbtiOptionMapper optionMapper) {
        this.questionMapper = questionMapper;
        this.optionMapper = optionMapper;
    }

    @GetMapping("/questions")
    public Result<PageResult<MbtiQuestion>> questionPage(
            @RequestParam(required = false) String dimension,
            @RequestParam(defaultValue = "1") Integer page,
            @RequestParam(defaultValue = "10") Integer size) {
        Page<MbtiQuestion> result = questionMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<MbtiQuestion>()
                .eq(StringUtils.hasText(dimension), MbtiQuestion::getDimension, dimension)
                .orderByAsc(MbtiQuestion::getSortOrder));
        return Result.success(new PageResult<>(result.getRecords(), result.getTotal(), page, size));
    }

    /**
     * 查询题目详情。
     */
    @GetMapping("/questions/{id}")
    public Result<MbtiQuestion> questionDetail(@PathVariable Long id) {
        return Result.success(requireQuestion(id));
    }

    /**
     * 创建题目。
     */
    @PostMapping("/questions")
    public Result<MbtiQuestion> createQuestion(@RequestBody MbtiQuestion question) {
        question.setId(null);
        question.setStatus(StringUtils.hasText(question.getStatus()) ? question.getStatus() : "ENABLED");
        question.setSortOrder(question.getSortOrder() == null ? 0 : question.getSortOrder());
        questionMapper.insert(question);
        return Result.success(question);
    }

    /**
     * 更新题目。
     */
    @PutMapping("/questions/{id}")
    public Result<MbtiQuestion> updateQuestion(@PathVariable Long id, @RequestBody MbtiQuestion question) {
        requireQuestion(id);
        question.setId(id);
        questionMapper.updateById(question);
        return Result.success(questionMapper.selectById(id));
    }

    /**
     * 删除题目。
     */
    @DeleteMapping("/questions/{id}")
    public Result<Void> deleteQuestion(@PathVariable Long id) {
        requireQuestion(id);
        questionMapper.deleteById(id);
        optionMapper.delete(new LambdaQueryWrapper<MbtiOption>().eq(MbtiOption::getQuestionId, id));
        return Result.success();
    }

    /**
     * 查询选项列表。
     */
    @GetMapping("/questions/{questionId}/options")
    public Result<List<MbtiOption>> optionList(@PathVariable Long questionId) {
        return Result.success(optionMapper.selectList(new LambdaQueryWrapper<MbtiOption>()
                .eq(MbtiOption::getQuestionId, questionId)
                .orderByAsc(MbtiOption::getSortOrder)));
    }

    /**
     * 创建选项。
     */
    @PostMapping("/questions/{questionId}/options")
    public Result<MbtiOption> createOption(@PathVariable Long questionId, @RequestBody MbtiOption option) {
        requireQuestion(questionId);
        option.setId(null);
        option.setQuestionId(questionId);
        option.setScore(option.getScore() == null ? 1 : option.getScore());
        option.setSortOrder(option.getSortOrder() == null ? 0 : option.getSortOrder());
        optionMapper.insert(option);
        return Result.success(option);
    }

    /**
     * 更新选项。
     */
    @PutMapping("/options/{id}")
    public Result<MbtiOption> updateOption(@PathVariable Long id, @RequestBody MbtiOption option) {
        requireOption(id);
        option.setId(id);
        optionMapper.updateById(option);
        return Result.success(optionMapper.selectById(id));
    }

    /**
     * 删除选项。
     */
    @DeleteMapping("/options/{id}")
    public Result<Void> deleteOption(@PathVariable Long id) {
        requireOption(id);
        optionMapper.deleteById(id);
        return Result.success();
    }

    /**
     * 获取题目，不存在时抛出异常。
     */
    private MbtiQuestion requireQuestion(Long id) {
        MbtiQuestion question = questionMapper.selectById(id);
        if (question == null) {
            throw new BusinessException("测试题不存在");
        }
        return question;
    }

    /**
     * 获取选项，不存在时抛出异常。
     */
    private MbtiOption requireOption(Long id) {
        MbtiOption option = optionMapper.selectById(id);
        if (option == null) {
            throw new BusinessException("测试选项不存在");
        }
        return option;
    }
}