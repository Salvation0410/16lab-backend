package com.lab16.module.personality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.personality.entity.PersonalityVariant;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for personality variant persistence operations.
 */
@Mapper
public interface PersonalityVariantMapper extends BaseMapper<PersonalityVariant> {
}
