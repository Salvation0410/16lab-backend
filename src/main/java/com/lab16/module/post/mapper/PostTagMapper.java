package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.PostTag;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for post tag persistence operations.
 */
@Mapper
public interface PostTagMapper extends BaseMapper<PostTag> {
}
