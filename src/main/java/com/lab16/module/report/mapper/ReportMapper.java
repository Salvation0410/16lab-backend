package com.lab16.module.report.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.lab16.module.report.entity.Report;
import org.apache.ibatis.annotations.Mapper;

/**
 * 负责举报数据访问的 Mapper 接口。
 */
@Mapper
public interface ReportMapper extends BaseMapper<Report> {
}