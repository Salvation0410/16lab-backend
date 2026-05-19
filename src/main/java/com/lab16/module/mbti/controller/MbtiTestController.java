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
 * REST controller for mbti test operations.
 */
@RestController
@RequestMapping("/api/mbti")
public class MbtiTestController {

    private final MbtiTestService mbtiTestService;

    public MbtiTestController(MbtiTestService mbtiTestService) {
        this.mbtiTestService = mbtiTestService;
    }

    /**
     * Handles the questions flow for the API request.
     */
    @GetMapping("/questions")
    public Result<List<MbtiQuestionVO>> questions() {
        return Result.success(mbtiTestService.questions());
    }

    /**
     * Handles the submit flow for the API request.
     */
    @PostMapping("/submit")
    public Result<MbtiResultVO> submit(@Valid @RequestBody SubmitMbtiTestDTO dto) {
        return Result.success(mbtiTestService.submit(dto, SecurityUtils.getCurrentUserId()));
    }

    /**
     * Handles the record flow for the API request.
     */
    @GetMapping("/records/{id}")
    public Result<MbtiResultVO> record(@PathVariable Long id) {
        return Result.success(mbtiTestService.record(id, SecurityUtils.getCurrentUserId()));
    }

    /**
     * Persists to profile for the API request.
     */
    @PostMapping("/records/{id}/save-to-profile")
    public Result<Void> saveToProfile(@PathVariable Long id) {
        mbtiTestService.saveToProfile(id, SecurityUtils.requireUserId());
        return Result.success();
    }
}
