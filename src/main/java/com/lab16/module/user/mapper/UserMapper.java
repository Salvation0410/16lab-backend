package com.lab16.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责用户数据访问的 Mapper 接口。
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}