package com.lab16.module.community.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.community.entity.Community;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责社区数据访问的 Mapper 接口。
 */
@Mapper
public interface CommunityMapper extends BaseMapper<Community> {
}