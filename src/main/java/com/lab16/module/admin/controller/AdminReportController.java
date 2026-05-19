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
 * REST controller for admin report operations.
 */
@RestController
@RequestMapping("/api/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Handles the page flow for the API request.
     */
    @GetMapping
    public Result<PageResult<AdminReportVO>> page(ReportQueryDTO dto) {
        return Result.success(reportService.page(dto));
    }

    /**
     * Handles the process flow for the API request.
     */
    @PutMapping("/{id}/process")
    public Result<Void> process(@PathVariable Long id, @Valid @RequestBody ProcessReportDTO dto) {
        reportService.process(id, dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}
