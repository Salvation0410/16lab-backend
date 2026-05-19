package com.lab16.module.community.controller;

import com.lab16.common.result.Result;
import com.lab16.module.community.service.CommunityService;
import com.lab16.module.community.vo.CommunityVO;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for community operations.
 */
@RestController
@RequestMapping("/api/communities")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    /**
     * Handles the list flow for the API request.
     */
    @GetMapping
    public Result<List<CommunityVO>> list(@RequestParam(required = false) String type) {
        return Result.success(communityService.list(type));
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @GetMapping("/{id}")
    public Result<CommunityVO> detail(@PathVariable Long id) {
        return Result.success(communityService.detail(id));
    }
}
