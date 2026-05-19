package com.lab16.module.mbti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.mbti.entity.MbtiTestAnswer;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for mbti test answer persistence operations.
 */
@Mapper
public interface MbtiTestAnswerMapper extends BaseMapper<MbtiTestAnswer> {
}
