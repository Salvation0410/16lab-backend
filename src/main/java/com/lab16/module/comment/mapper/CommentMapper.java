package com.lab16.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.comment.entity.Comment;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for comment persistence operations.
 */
@Mapper
public interface CommentMapper extends BaseMapper<Comment> {
}
