package com.lab16.module.community.service;

import com.lab16.module.community.vo.CommunityVO;
import java.util.List;

/**
 * 定义社区相关业务能力的服务接口。
 */
public interface CommunityService {

    List<CommunityVO> list(String type);

    CommunityVO detail(Long id);
}