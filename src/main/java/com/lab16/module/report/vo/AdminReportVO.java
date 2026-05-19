package com.lab16.module.report.vo;

import java.time.LocalDateTime;
import lombok.Data;

/**
 * View object for admin report responses.
 */
@Data
public class AdminReportVO {

    private Long id;
    private Long reporterId;
    private String reporterName;
    private String reporterAvatarUrl;
    private String targetType;
    private Long targetId;
    private String targetSummary;
    private String reasonType;
    private String reasonLabel;
    private String reasonDetail;
    private String status;
    private Long handlerId;
    private String handlerName;
    private String handleResult;
    private LocalDateTime handleTime;
    private LocalDateTime createTime;
}
