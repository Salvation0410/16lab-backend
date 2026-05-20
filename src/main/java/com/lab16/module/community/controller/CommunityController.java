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
 * 处理社区相关请求的控制器。
 */
@RestController
@RequestMapping("/api/communities")
public class CommunityController {

    private final CommunityService communityService;

    public CommunityController(CommunityService communityService) {
        this.communityService = communityService;
    }

    /**
     * 查询社区列表。
     */
    @GetMapping
    public Result<List<CommunityVO>> list(@RequestParam(required = false) String type) {
        return Result.success(communityService.list(type));
    }

    /**
     * 查询社区详情。
     */
    @GetMapping("/{id}")
    public Result<CommunityVO> detail(@PathVariable Long id) {
        return Result.success(communityService.detail(id));
    }
}