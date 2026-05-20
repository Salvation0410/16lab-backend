package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.Tag;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责标签数据访问的 Mapper 接口。
 */
@Mapper
public interface TagMapper extends BaseMapper<Tag> {
}