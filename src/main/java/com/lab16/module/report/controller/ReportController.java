package com.lab16.module.report.controller;

import com.lab16.common.result.Result;
import com.lab16.module.report.dto.CreateReportDTO;
import com.lab16.module.report.service.ReportService;
import com.lab16.security.SecurityUtils;
import jakarta.validation.Valid;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for report operations.
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * Handles the reasons flow for the API request.
     */
    @GetMapping("/reasons")
    public Result<List<Map<String, String>>> reasons() {
        return Result.success(reportService.reasons());
    }

    /**
     * Creates the requested resource for the API request.
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateReportDTO dto) {
        reportService.create(dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}
