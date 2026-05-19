package com.lab16.module.user.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.user.entity.UserMbtiHistory;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for user mbti history persistence operations.
 */
@Mapper
public interface UserMbtiHistoryMapper extends BaseMapper<UserMbtiHistory> {
}
