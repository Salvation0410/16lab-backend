package com.lab16.module.post.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.post.dto.AuditRejectDTO;
import com.lab16.module.post.entity.PostVersion;

/**
 * Service contract for post audit operations.
 */
public interface PostAuditService {

    PageResult<PostVersion> pending(Integer page, Integer size);

    void approve(Long versionId, Long adminId);

    void reject(Long versionId, AuditRejectDTO dto, Long adminId);
}
