package com.lab16.module.personality.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.personality.entity.PersonalityType;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责人格类型数据访问的 Mapper 接口。
 */
@Mapper
public interface PersonalityTypeMapper extends BaseMapper<PersonalityType> {
}