package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.PostVersion;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for post version persistence operations.
 */
@Mapper
public interface PostVersionMapper extends BaseMapper<PostVersion> {
}
