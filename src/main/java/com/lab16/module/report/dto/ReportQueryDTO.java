package com.lab16.module.report.dto;

import lombok.Data;

/**
 * 举报 Query请求参数对象。
 */
@Data
public class ReportQueryDTO {

    private String status;
    private String targetType;
    private String reasonType;
    private Long reporterId;
    private Long handlerId;
    private String startDate;
    private String endDate;
    private Integer page = 1;
    private Integer size = 10;
}