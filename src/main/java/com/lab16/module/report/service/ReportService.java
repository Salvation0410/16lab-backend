package com.lab16.module.report.service;

import com.lab16.common.result.PageResult;
import com.lab16.module.report.dto.CreateReportDTO;
import com.lab16.module.report.dto.ProcessReportDTO;
import com.lab16.module.report.dto.ReportQueryDTO;
import com.lab16.module.report.entity.Report;
import com.lab16.module.report.vo.AdminReportVO;
import java.util.List;
import java.util.Map;

/**
 * Service contract for report operations.
 */
public interface ReportService {

    List<Map<String, String>> reasons();

    void create(CreateReportDTO dto, Long reporterId);

    PageResult<AdminReportVO> page(ReportQueryDTO dto);

    void process(Long id, ProcessReportDTO dto, Long adminId);
}
