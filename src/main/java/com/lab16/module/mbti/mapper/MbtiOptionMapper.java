package com.lab16.module.mbti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.mbti.entity.MbtiOption;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for mbti option persistence operations.
 */
@Mapper
public interface MbtiOptionMapper extends BaseMapper<MbtiOption> {
}
