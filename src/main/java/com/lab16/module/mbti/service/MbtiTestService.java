package com.lab16.module.mbti.service;

import com.lab16.module.mbti.dto.SubmitMbtiTestDTO;
import com.lab16.module.mbti.vo.MbtiQuestionVO;
import com.lab16.module.mbti.vo.MbtiResultVO;
import java.util.List;

/**
 * 定义MBTI 测试相关业务能力的服务接口。
 */
public interface MbtiTestService {

    List<MbtiQuestionVO> questions();

    MbtiResultVO submit(SubmitMbtiTestDTO dto, Long userId);

    MbtiResultVO record(Long id, Long currentUserId);

    void saveToProfile(Long recordId, Long userId);
}