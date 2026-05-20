package com.lab16.module.post.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.post.entity.PostImage;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责帖子图片数据访问的 Mapper 接口。
 */
@Mapper
public interface PostImageMapper extends BaseMapper<PostImage> {
}