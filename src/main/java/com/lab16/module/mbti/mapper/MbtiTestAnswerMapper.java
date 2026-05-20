package com.lab16.module.mbti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.mbti.entity.MbtiTestAnswer;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责MBTI 测试答案数据访问的 Mapper 接口。
 */
@Mapper
public interface MbtiTestAnswerMapper extends BaseMapper<MbtiTestAnswer> {
}