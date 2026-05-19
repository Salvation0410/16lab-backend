package com.lab16.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.user.entity.User;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for user persistence operations.
 */
@Mapper
public interface UserMapper extends BaseMapper<User> {
}
