package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.Post;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for post persistence operations.
 */
@Mapper
public interface PostMapper extends BaseMapper<Post> {
}
