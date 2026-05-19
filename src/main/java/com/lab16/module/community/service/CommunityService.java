package com.lab16.module.community.service;

import com.lab16.module.community.vo.CommunityVO;
import java.util.List;

/**
 * Service contract for community operations.
 */
public interface CommunityService {

    List<CommunityVO> list(String type);

    CommunityVO detail(Long id);
}
