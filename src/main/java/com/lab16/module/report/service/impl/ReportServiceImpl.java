package com.lab16.module.report.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.lab16.common.exception.BusinessException;
import com.lab16.common.result.PageResult;
import com.lab16.module.report.dto.CreateReportDTO;
import com.lab16.module.report.dto.ProcessReportDTO;
import com.lab16.module.report.dto.ReportQueryDTO;
import com.lab16.module.report.entity.Report;
import com.lab16.module.report.mapper.ReportMapper;
import com.lab16.module.report.service.ReportService;
import com.lab16.module.report.vo.AdminReportVO;
import com.lab16.module.comment.entity.Comment;
import com.lab16.module.comment.mapper.CommentMapper;
import com.lab16.module.post.entity.Post;
import com.lab16.module.post.mapper.PostMapper;
import com.lab16.module.user.entity.User;
import com.lab16.module.user.entity.UserProfile;
import com.lab16.module.user.mapper.UserMapper;
import com.lab16.module.user.mapper.UserProfileMapper;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation for report operations.
 */
@Service
public class ReportServiceImpl implements ReportService {

    private final ReportMapper reportMapper;
    private final UserMapper userMapper;
    private final UserProfileMapper userProfileMapper;
    private final PostMapper postMapper;
    private final CommentMapper commentMapper;

    public ReportServiceImpl(ReportMapper reportMapper, UserMapper userMapper, UserProfileMapper userProfileMapper, PostMapper postMapper, CommentMapper commentMapper) {
        this.reportMapper = reportMapper;
        this.userMapper = userMapper;
        this.userProfileMapper = userProfileMapper;
        this.postMapper = postMapper;
        this.commentMapper = commentMapper;
    }

    /**
     * Handles the reasons flow.
     */
    @Override
    public List<Map<String, String>> reasons() {
        return List.of(
                Map.of("type", "SPAM", "label", "垃圾广告"),
                Map.of("type", "PORN", "label", "色情低俗"),
                Map.of("type", "INSULT", "label", "辱骂攻击"),
                Map.of("type", "DISCRIMINATION", "label", "引战歧视"),
                Map.of("type", "ILLEGAL", "label", "违法违规"),
                Map.of("type", "PRIVACY", "label", "隐私泄露"),
                Map.of("type", "FAKE", "label", "虚假信息"),
                Map.of("type", "OTHER", "label", "其他原因"));
    }

    /**
     * Creates the requested resource.
     */
    @Override
    public void create(CreateReportDTO dto, Long reporterId) {
        Report report = new Report();
        report.setReporterId(reporterId);
        report.setTargetType(dto.getTargetType());
        report.setTargetId(dto.getTargetId());
        report.setReasonType(dto.getReasonType());
        report.setReasonDetail(dto.getReasonDetail());
        report.setStatus("PENDING");
        reportMapper.insert(report);
    }

    /**
     * Handles the page flow.
     */
    @Override
    public PageResult<AdminReportVO> page(ReportQueryDTO dto) {
        Integer page = dto.getPage() == null ? 1 : dto.getPage();
        Integer size = dto.getSize() == null ? 10 : dto.getSize();
        Page<Report> result = reportMapper.selectPage(new Page<>(page, size), new LambdaQueryWrapper<Report>()
                .eq(StringUtils.hasText(dto.getStatus()), Report::getStatus, dto.getStatus())
                .eq(StringUtils.hasText(dto.getTargetType()), Report::getTargetType, dto.getTargetType())
                .eq(StringUtils.hasText(dto.getReasonType()), Report::getReasonType, dto.getReasonType())
                .eq(dto.getReporterId() != null, Report::getReporterId, dto.getReporterId())
                .eq(dto.getHandlerId() != null, Report::getHandlerId, dto.getHandlerId())
                .ge(StringUtils.hasText(dto.getStartDate()), Report::getCreateTime, parseStart(dto.getStartDate()))
                .le(StringUtils.hasText(dto.getEndDate()), Report::getCreateTime, parseEnd(dto.getEndDate()))
                .orderByDesc(Report::getCreateTime));
        return new PageResult<>(result.getRecords().stream().map(this::toAdminVO).toList(), result.getTotal(), page, size);
    }

    /**
     * Handles the process flow.
     */
    @Override
    public void process(Long id, ProcessReportDTO dto, Long adminId) {
        Report report = reportMapper.selectById(id);
        if (report == null) {
            throw new BusinessException("举报不存在");
        }
        report.setStatus(dto.getStatus());
        report.setHandleResult(dto.getHandleResult());
        report.setHandlerId(adminId);
        report.setHandleTime(LocalDateTime.now());
        reportMapper.updateById(report);
    }

    /**
     * Converts data to admin vo.
     */
    private AdminReportVO toAdminVO(Report report) {
        AdminReportVO vo = new AdminReportVO();
        vo.setId(report.getId());
        vo.setReporterId(report.getReporterId());
        vo.setTargetType(report.getTargetType());
        vo.setTargetId(report.getTargetId());
        vo.setReasonType(report.getReasonType());
        vo.setReasonLabel(reasonLabel(report.getReasonType()));
        vo.setReasonDetail(report.getReasonDetail());
        vo.setStatus(report.getStatus());
        vo.setHandlerId(report.getHandlerId());
        vo.setHandleResult(report.getHandleResult());
        vo.setHandleTime(report.getHandleTime());
        vo.setCreateTime(report.getCreateTime());
        fillReporter(vo, report.getReporterId());
        fillHandler(vo, report.getHandlerId());
        vo.setTargetSummary(targetSummary(report.getTargetType(), report.getTargetId()));
        return vo;
    }

    /**
     * Fills reporter.
     */
    private void fillReporter(AdminReportVO vo, Long reporterId) {
        User user = userMapper.selectById(reporterId);
        if (user != null) {
            vo.setReporterName(user.getUsername());
        }
        UserProfile profile = userProfileMapper.selectOne(new LambdaQueryWrapper<UserProfile>().eq(UserProfile::getUserId, reporterId));
        if (profile != null) {
            vo.setReporterName(profile.getNickname());
            vo.setReporterAvatarUrl(profile.getAvatarUrl());
        }
    }

    /**
     * Fills handler.
     */
    private void fillHandler(AdminReportVO vo, Long handlerId) {
        if (handlerId == null) {
            return;
        }
        User user = userMapper.selectById(handlerId);
        if (user != null) {
            vo.setHandlerName(user.getUsername());
        }
    }

    /**
     * Handles the target summary flow.
     */
    private String targetSummary(String targetType, Long targetId) {
        if ("POST".equals(targetType)) {
            Post post = postMapper.selectById(targetId);
            return post == null ? null : post.getTitle();
        }
        if ("COMMENT".equals(targetType)) {
            Comment comment = commentMapper.selectById(targetId);
            return comment == null ? null : comment.getContent();
        }
        if ("USER".equals(targetType)) {
            User user = userMapper.selectById(targetId);
            return user == null ? null : user.getUsername();
        }
        return null;
    }

    /**
     * Handles the reason label flow.
     */
    private String reasonLabel(String reasonType) {
        return reasons().stream()
                .filter(reason -> reasonType.equals(reason.get("type")))
                .findFirst()
                .map(reason -> reason.get("label"))
                .orElse(reasonType);
    }

    /**
     * Parses start.
     */
    private LocalDateTime parseStart(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).atStartOfDay() : null;
    }

    /**
     * Parses end.
     */
    private LocalDateTime parseEnd(String date) {
        return StringUtils.hasText(date) ? LocalDate.parse(date).plusDays(1).atStartOfDay().minusNanos(1) : null;
    }
}
