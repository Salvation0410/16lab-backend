package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.PostImage;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for post image persistence operations.
 */
@Mapper
public interface PostImageMapper extends BaseMapper<PostImage> {
}
