package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.Follow;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for follow persistence operations.
 */
@Mapper
public interface FollowMapper extends BaseMapper<Follow> {
}
