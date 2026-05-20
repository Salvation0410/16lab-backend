package com.lab16.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.user.entity.UserProfile;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责用户资料数据访问的 Mapper 接口。
 */
@Mapper
public interface UserProfileMapper extends BaseMapper<UserProfile> {
}