package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for tag persistence operations.
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}
