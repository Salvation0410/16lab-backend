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
 * 处理举报相关请求的控制器。
 */
@RestController
@RequestMapping("/api/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    /**
     * 查询举报原因列表。
     */
    @GetMapping("/reasons")
    public Result<List<Map<String, String>>> reasons() {
        return Result.success(reportService.reasons());
    }

    /**
     * 创建举报。
     */
    @PostMapping
    public Result<Void> create(@Valid @RequestBody CreateReportDTO dto) {
        reportService.create(dto, SecurityUtils.requireUserId());
        return Result.success();
    }
}