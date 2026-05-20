package com.lab16.module.post.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.post.dto.AuditRejectDTO;
import com.lab16.module.post.entity.PostVersion;

/**
 * 定义帖子审核相关业务能力的服务接口。
 */
public interface PostAuditService {

    PageResult<PostVersion> pending(Integer page, Integer size);

    void approve(Long versionId, Long adminId);

    void reject(Long versionId, AuditRejectDTO dto, Long adminId);
}