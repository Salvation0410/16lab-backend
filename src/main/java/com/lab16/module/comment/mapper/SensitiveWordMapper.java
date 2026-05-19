package com.lab16.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.comment.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for sensitive word persistence operations.
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}
