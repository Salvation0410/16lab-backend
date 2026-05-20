package com.lab16.module.mbti.controller;

import com.lab16.common.result.Result;
import com.lab16.module.mbti.dto.SubmitMbtiTestDTO;
import com.lab16.module.mbti.service.MbtiTestService;
import com.lab16.module.mbti.vo.MbtiQuestionVO;
import com.lab16.module.mbti.vo.MbtiResultVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理MBTI 测试相关请求的控制器。
 */
@RestController
@RequestMapping("/api/mbti")
public class MbtiTestController {

    private final MbtiTestService mbtiTestService;

    public MbtiTestController(MbtiTestService mbtiTestService) {
        this.mbtiTestService = mbtiTestService;
    }

    /**
     * 查询 MBTI 题目列表。
     */
    @GetMapping("/questions")
    public Result<List<MbtiQuestionVO>> questions() {
        return Result.success(mbtiTestService.questions());
    }

    /**
     * 提交 MBTI 测试答案。
     */
    @PostMapping("/submit")
    public Result<MbtiResultVO> submit(@Valid @RequestBody SubmitMbtiTestDTO dto) {
        return Result.success(mbtiTestService.submit(dto, SecurityUtils.getCurrentUserId()));
    }

    /**
     * 查询记录详情。
     */
    @GetMapping("/records/{id}")
    public Result<MbtiResultVO> record(@PathVariable Long id) {
        return Result.success(mbtiTestService.record(id, SecurityUtils.getCurrentUserId()));
    }

    /**
     * 将结果保存到用户资料。
     */
    @PostMapping("/records/{id}/save-to-profile")
    public Result<Void> saveToProfile(@PathVariable Long id) {
        mbtiTestService.saveToProfile(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}