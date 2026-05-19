package com.lab16.module.interaction.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.interaction.entity.Notification;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for notification persistence operations.
 */
@Mapper
public interface NotificationMapper extends BaseMapper<Notification> {
}
