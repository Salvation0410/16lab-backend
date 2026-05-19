package com.lab16.module.mbti.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.mbti.entity.MbtiTestRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for mbti test record persistence operations.
 */
@Mapper
public interface MbtiTestRecordMapper extends BaseMapper<MbtiTestRecord> {
}
