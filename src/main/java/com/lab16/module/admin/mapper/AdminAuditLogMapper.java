package com.lab16.module.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.admin.entity.AdminAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for admin audit log persistence operations.
 */
@Mapper
public interface AdminAuditLogMapper extends BaseMapper<AdminAuditLog> {
}
