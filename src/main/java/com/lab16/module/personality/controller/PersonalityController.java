package com.lab16.module.personality.controller;

import com.lab16.common.result.Result;
import com.lab16.module.personality.service.PersonalityService;
import com.lab16.module.personality.vo.PersonalityCardVO;
import com.lab16.module.personality.vo.PersonalityDetailVO;
import com.lab16.module.personality.vo.PersonalityVariantVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理人格相关请求的控制器。
 */
@RestController
@RequestMapping("/api/personalities")
public class PersonalityController {

    private final PersonalityService personalityService;

    public PersonalityController(PersonalityService personalityService) {
        this.personalityService = personalityService;
    }

    /**
     * 查询人格列表。
     */
    @GetMapping
    public Result<List<PersonalityCardVO>> list() {
        return Result.success(personalityService.listEnabled());
    }

    /**
     * 查询人格详情。
     */
    @GetMapping("/{code}")
    public Result<PersonalityDetailVO> detail(@PathVariable String code) {
        return Result.success(personalityService.getByCode(code));
    }

    /**
     * 处理variants逻辑。
     */
    @GetMapping("/{code}/variants")
    public Result<List<PersonalityVariantVO>> variants(@PathVariable String code) {
        return Result.success(personalityService.listVariants(code));
    }

    /**
     * 处理变体逻辑。
     */
    @GetMapping("/{code}/{variant}")
    public Result<PersonalityVariantVO> variant(@PathVariable String code, @PathVariable String variant) {
        return Result.success(personalityService.getVariant(code, variant));
    }
}