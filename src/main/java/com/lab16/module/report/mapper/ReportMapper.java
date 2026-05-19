package com.lab16.module.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.report.entity.Report;
import org.apache.ibatis.annotations.Mapper;

/**
 * MyBatis mapper for report persistence operations.
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {
}
