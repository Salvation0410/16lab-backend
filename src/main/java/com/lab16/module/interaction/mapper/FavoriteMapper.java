package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for favorite persistence operations.
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}
