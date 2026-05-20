package com.lab16.module.admin.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.admin.entity.AdminAuditLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责后台审核 Log数据访问的 Mapper 接口。
 */
@Mapper
public interface AdminAuditLogMapper extends BaseMapper<AdminAuditLog> {
}