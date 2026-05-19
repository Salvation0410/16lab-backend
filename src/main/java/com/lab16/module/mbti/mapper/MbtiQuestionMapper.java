package com.lab16.module.mbti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.mbti.entity.MbtiQuestion;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for mbti question persistence operations.
 */
@Mapper
public interface MbtiQuestionMapper extends BaseMapper<MbtiQuestion> {
}
