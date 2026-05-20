package com.lab16.module.admin.controller;

import com.lab16.common.result.PageResult;
import com.lab16.common.result.Result;
import com.lab16.module.report.dto.ProcessReportDTO;
import com.lab16.module.report.dto.ReportQueryDTO;
import com.lab16.module.report.service.ReportService;
import com.lab16.module.report.vo.AdminReportVO;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 处理后台举报相关请求的控制器。
 */
@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 分页查询后台举报数据。
     */
    @GetMapping
    public Result<PageResult<AdminReportVO>> page(ReportQueryDTO dto) {
        return Result.success(reportService.page(dto));
    }

    /**
     * 处理处理逻辑。
     */
    @PutMapping("/{id}/process")
    public Result<Void> process(@PathVariable Long id, @Valid @RequestBody ProcessReportDTO dto) {
        reportService.process(id, dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}