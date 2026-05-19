package com.lab16.module.community.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.community.entity.Community;
import com.lab16.module.community.mapper.CommunityMapper;
import com.lab16.module.community.service.CommunityService;
import com.lab16.module.community.vo.CommunityVO;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation for community operations.
 */
@Service
public class CommunityServiceImpl implements CommunityService {

    private final CommunityMapper communityMapper;

    public CommunityServiceImpl(CommunityMapper communityMapper) {
        this.communityMapper = communityMapper;
    }

    /**
     * Handles the list flow.
     */
    @Override
    public List<CommunityVO> list(String type) {
        return communityMapper.selectList(new LambdaQueryWrapper<Community>()
                        .eq(Community::getStatus, "ENABLED")
                        .eq(StringUtils.hasText(type), Community::getType, type)
                        .orderByAsc(Community::getSortOrder))
                .stream()
                .map(this::toVO)
                .toList();
    }

    /**
     * Loads the detailed view of the requested resource.
     */
    @Override
    public CommunityVO detail(Long id) {
        Community community = communityMapper.selectById(id);
        if (community == null || !"ENABLED".equals(community.getStatus())) {
            throw new BusinessException("社区不存在");
        }
        return toVO(community);
    }

    /**
     * Converts data to vo.
     */
    private CommunityVO toVO(Community community) {
        CommunityVO vo = new CommunityVO();
        vo.setId(community.getId());
        vo.setName(community.getName());
        vo.setCode(community.getCode());
        vo.setType(community.getType());
        vo.setDescription(community.getDescription());
        vo.setCoverUrl(community.getCoverUrl());
        vo.setPostCount(community.getPostCount());
        vo.setFollowCount(community.getFollowCount());
        return vo;
    }
}
