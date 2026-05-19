package com.lab16.module.mbti.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.mbti.dto.SubmitMbtiTestDTO;
import com.lab16.module.mbti.entity.MbtiOption;
import com.lab16.module.mbti.entity.MbtiQuestion;
import com.lab16.module.mbti.entity.MbtiTestAnswer;
import com.lab16.module.mbti.entity.MbtiTestRecord;
import com.lab16.module.mbti.mapper.MbtiOptionMapper;
import com.lab16.module.mbti.mapper.MbtiQuestionMapper;
import com.lab16.module.mbti.mapper.MbtiTestAnswerMapper;
import com.lab16.module.mbti.mapper.MbtiTestRecordMapper;
import com.lab16.module.mbti.service.MbtiTestService;
import com.lab16.module.mbti.vo.MbtiQuestionVO;
import com.lab16.module.mbti.vo.MbtiResultVO;
import com.lab16.module.user.dto.UpdateMbtiDTO;
import com.lab16.module.user.service.UserProfileService;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * Service implementation for mbti test operations.
 */
@Service
public class MbtiTestServiceImpl implements MbtiTestService {

    private final MbtiQuestionMapper questionMapper;
    private final MbtiOptionMapper optionMapper;
    private final MbtiTestRecordMapper recordMapper;
    private final MbtiTestAnswerMapper answerMapper;
    private final UserProfileService userProfileService;

    public MbtiTestServiceImpl(
            MbtiQuestionMapper questionMapper,
            MbtiOptionMapper optionMapper,
            MbtiTestRecordMapper recordMapper,
            MbtiTestAnswerMapper answerMapper,
            UserProfileService userProfileService) {
        this.questionMapper = questionMapper;
        this.optionMapper = optionMapper;
        this.recordMapper = recordMapper;
        this.answerMapper = answerMapper;
        this.userProfileService = userProfileService;
    }

    /**
     * Handles the questions flow.
     */
    @Override
    public List<MbtiQuestionVO> questions() {
        return questionMapper.selectList(new LambdaQueryWrapper<MbtiQuestion>()
                        .eq(MbtiQuestion::getStatus, "ENABLED")
                        .orderByAsc(MbtiQuestion::getSortOrder))
                .stream()
                .map(question -> {
                    MbtiQuestionVO vo = new MbtiQuestionVO();
                    vo.setId(question.getId());
                    vo.setTitle(question.getTitle());
                    vo.setDimension(question.getDimension());
                    vo.setSortOrder(question.getSortOrder());
                    vo.setOptions(optionMapper.selectList(new LambdaQueryWrapper<MbtiOption>()
                                    .eq(MbtiOption::getQuestionId, question.getId())
                                    .orderByAsc(MbtiOption::getSortOrder))
                            .stream()
                            .map(option -> {
                                MbtiQuestionVO.OptionVO optionVO = new MbtiQuestionVO.OptionVO();
                                optionVO.setId(option.getId());
                                optionVO.setContent(option.getContent());
                                optionVO.setSortOrder(option.getSortOrder());
                                return optionVO;
                            })
                            .toList());
                    return vo;
                })
                .toList();
    }

    /**
     * Handles the submit flow.
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public MbtiResultVO submit(SubmitMbtiTestDTO dto, Long userId) {
        // 当前测试固定按 18 道启用题计算，避免后台误改题库后产生不可信结果。
        List<MbtiQuestion> enabledQuestions = questionMapper.selectList(new LambdaQueryWrapper<MbtiQuestion>()
                .eq(MbtiQuestion::getStatus, "ENABLED"));
        if (enabledQuestions.size() != 18) {
            throw new BusinessException("测试题配置异常，需要启用18道题");
        }
        if (dto.getAnswers().size() != enabledQuestions.size()) {
            throw new BusinessException("请完成全部18道测试题");
        }
        Set<Long> enabledQuestionIds = enabledQuestions.stream().map(MbtiQuestion::getId).collect(java.util.stream.Collectors.toSet());
        Set<Long> answeredQuestionIds = new HashSet<>();
        Map<String, Integer> scores = new HashMap<>();
        for (String key : List.of("E", "I", "S", "N", "T", "F", "J", "P")) {
            scores.put(key, 0);
        }
        for (SubmitMbtiTestDTO.AnswerItem answer : dto.getAnswers()) {
            if (!enabledQuestionIds.contains(answer.getQuestionId()) || !answeredQuestionIds.add(answer.getQuestionId())) {
                throw new BusinessException("测试答案不完整或存在重复题目");
            }
            MbtiOption option = optionMapper.selectById(answer.getOptionId());
            if (option == null || !option.getQuestionId().equals(answer.getQuestionId())) {
                throw new BusinessException("测试选项不存在");
            }
            scores.put(option.getDirection(), scores.get(option.getDirection()) + option.getScore());
        }
        String result = (scores.get("E") >= scores.get("I") ? "E" : "I")
                + (scores.get("S") >= scores.get("N") ? "S" : "N")
                + (scores.get("T") >= scores.get("F") ? "T" : "F")
                + (scores.get("J") >= scores.get("P") ? "J" : "P");
        MbtiTestRecord record = new MbtiTestRecord();
        record.setUserId(userId);
        record.setResultMbti(result);
        record.setEScore(scores.get("E"));
        record.setIScore(scores.get("I"));
        record.setSScore(scores.get("S"));
        record.setNScore(scores.get("N"));
        record.setTScore(scores.get("T"));
        record.setFScore(scores.get("F"));
        record.setJScore(scores.get("J"));
        record.setPScore(scores.get("P"));
        recordMapper.insert(record);

        for (SubmitMbtiTestDTO.AnswerItem answer : dto.getAnswers()) {
            MbtiOption option = optionMapper.selectById(answer.getOptionId());
            MbtiTestAnswer entity = new MbtiTestAnswer();
            entity.setRecordId(record.getId());
            entity.setQuestionId(answer.getQuestionId());
            entity.setOptionId(answer.getOptionId());
            entity.setDirection(option.getDirection());
            entity.setScore(option.getScore());
            answerMapper.insert(entity);
        }
        return toResult(record);
    }

    /**
     * Handles the record flow.
     */
    @Override
    public MbtiResultVO record(Long id, Long currentUserId) {
        MbtiTestRecord record = recordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("测试记录不存在");
        }
        if (record.getUserId() != null && !record.getUserId().equals(currentUserId)) {
            throw new BusinessException(403, "无权查看该测试记录");
        }
        return toResult(record);
    }

    /**
     * Persists to profile.
     */
    @Override
    public void saveToProfile(Long recordId, Long userId) {
        MbtiTestRecord record = recordMapper.selectById(recordId);
        if (record == null) {
            throw new BusinessException("测试记录不存在");
        }
        if (record.getUserId() != null && !record.getUserId().equals(userId)) {
            throw new BusinessException(403, "无权保存该测试记录");
        }
        if (record.getUserId() == null) {
            record.setUserId(userId);
            recordMapper.updateById(record);
        }
        UpdateMbtiDTO dto = new UpdateMbtiDTO();
        dto.setMbti(record.getResultMbti());
        dto.setMbtiVisible(true);
        dto.setHistoryVisible(true);
        userProfileService.updateMbti(dto, userId);
    }

    /**
     * Converts data to result.
     */
    private MbtiResultVO toResult(MbtiTestRecord record) {
        MbtiResultVO vo = new MbtiResultVO();
        vo.setRecordId(record.getId());
        vo.setResultMbti(record.getResultMbti());
        vo.setDimensions(Map.of(
                "E", percent(record.getEScore(), record.getIScore()),
                "I", percent(record.getIScore(), record.getEScore()),
                "S", percent(record.getSScore(), record.getNScore()),
                "N", percent(record.getNScore(), record.getSScore()),
                "T", percent(record.getTScore(), record.getFScore()),
                "F", percent(record.getFScore(), record.getTScore()),
                "J", percent(record.getJScore(), record.getPScore()),
                "P", percent(record.getPScore(), record.getJScore())));
        return vo;
    }

    /**
     * Handles the percent flow.
     */
    private int percent(int value, int oppositeValue) {
        int total = value + oppositeValue;
        if (total == 0) {
            return 50;
        }
        return Math.round(value * 100f / total);
    }
}
