package com.lab16.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.user.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for user profile persistence operations.
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}
