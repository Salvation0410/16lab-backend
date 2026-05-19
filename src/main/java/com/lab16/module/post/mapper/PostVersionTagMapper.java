package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.PostVersionTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for post version tag persistence operations.
 */
@Mapper
public interface PostVersionTagMapper extends BaseMapper<PostVersionTag> {
}
