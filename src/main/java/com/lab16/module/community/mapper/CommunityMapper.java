package com.lab16.module.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.community.entity.Community;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for community persistence operations.
 */
@Mapper
public interface CommunityMapper extends BaseMapper<Community> {
}
