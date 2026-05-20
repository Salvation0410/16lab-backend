package com.lab16.module.comment.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.comment.entity.SensitiveWord;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责敏感词数据访问的 Mapper 接口。
 */
@Mapper
public interface SensitiveWordMapper extends BaseMapper<SensitiveWord> {
}