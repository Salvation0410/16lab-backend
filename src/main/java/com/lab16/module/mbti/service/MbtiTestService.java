package com.lab16.module.mbti.service;

import com.lab16.module.mbti.dto.SubmitMbtiTestDTO;
import com.lab16.module.mbti.vo.MbtiQuestionVO;
import com.lab16.module.mbti.vo.MbtiResultVO;
import java.util.List;

/**
 * Service contract for mbti test operations.
 */
public interface MbtiTestService {

    List<MbtiQuestionVO> questions();

    MbtiResultVO submit(SubmitMbtiTestDTO dto, Long userId);

    MbtiResultVO record(Long id, Long currentUserId);

    void saveToProfile(Long recordId, Long userId);
}
