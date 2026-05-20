package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.Favorite;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责收藏数据访问的 Mapper 接口。
 */
@Mapper
public interface FavoriteMapper extends BaseMapper<Favorite> {
}