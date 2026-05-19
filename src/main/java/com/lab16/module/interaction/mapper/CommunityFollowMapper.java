package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.CommunityFollow;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for community follow persistence operations.
 */
@Mapper
public interface CommunityFollowMapper extends BaseMapper<CommunityFollow> {
}
