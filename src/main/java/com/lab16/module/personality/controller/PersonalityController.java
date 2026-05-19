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
 * REST controller for personality operations.
 */
@RestController
@RequestMapping("/api/personalities")
public class PersonalityController {

    private final PersonalityService personalityService;

    public PersonalityController(PersonalityService personalityService) {
        this.personalityService = personalityService;
    }

    /**
     * Handles the list flow for the API request.
     */
    @GetMapping
    public Result<List<PersonalityCardVO>> list() {
        return Result.success(personalityService.listEnabled());
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{code}")
    public Result<PersonalityDetailVO> detail(@PathVariable String code) {
        return Result.success(personalityService.getByCode(code));
    }

    /**
     * Handles the variants flow for the API request.
     */
    @GetMapping("/{code}/variants")
    public Result<List<PersonalityVariantVO>> variants(@PathVariable String code) {
        return Result.success(personalityService.listVariants(code));
    }

    /**
     * Handles the variant flow for the API request.
     */
    @GetMapping("/{code}/{variant}")
    public Result<PersonalityVariantVO> variant(@PathVariable String code, @PathVariable String variant) {
        return Result.success(personalityService.getVariant(code, variant));
    }
}
