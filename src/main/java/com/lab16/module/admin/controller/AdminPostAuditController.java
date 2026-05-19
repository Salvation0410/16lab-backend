package com.lab16.module.admin.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.post.dto.AuditRejectDTO;
import com.lab16.module.post.entity.PostVersion;
import com.lab16.module.post.service.PostAuditService;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for admin post audit operations.
 */
@RestController
@RequestMapping("/api/admin/post-versions")
public class AdminPostAuditController {

    private final PostAuditService postAuditService;

    public AdminPostAuditController(PostAuditService postAuditService) {
        this.postAuditService = postAuditService;
    }

    /**
     * Handles the pending flow for the API request.
     */
    @GetMapping("/pending")
    public Result<PageResult<PostVersion>> pending(@RequestParam(defaultValue = "1") Integer page, @RequestParam(defaultValue = "10") Integer size) {
        return Result.success(postAuditService.pending(page, size));
    }

    /**
     * Handles the approve flow for the API request.
     */
    @PutMapping("/{id}/approve")
    public Result<Void> approve(@PathVariable Long id) {
        postAuditService.approve(id, SecurityUtils.requireUserId());
        return Result.success();
    }

    /**
     * Handles the reject flow for the API request.
     */
    @PutMapping("/{id}/reject")
    public Result<Void> reject(@PathVariable Long id, @Valid @RequestBody AuditRejectDTO dto) {
        postAuditService.reject(id, dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}
