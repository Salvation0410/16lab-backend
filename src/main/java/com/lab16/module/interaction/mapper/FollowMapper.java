package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.Follow;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责关注数据访问的 Mapper 接口。
 */
@Mapper
public interface FollowMapper extends BaseMapper<Follow> {
}