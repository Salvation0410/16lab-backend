package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.LikeRecord;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for like record persistence operations.
 */
@Mapper
public interface LikeRecordMapper extends BaseMapper<LikeRecord> {
}
