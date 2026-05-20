package com.lab16.module.personality.service;

import com.lab16.module.personality.vo.PersonalityCardVO;
import com.lab16.module.personality.vo.PersonalityDetailVO;
import com.lab16.module.personality.vo.PersonalityVariantVO;
import java.util.List;

/**
 * 定义人格相关业务能力的服务接口。
 */
public interface PersonalityService {

    List<PersonalityCardVO> listEnabled();

    PersonalityDetailVO getByCode(String code);

    List<PersonalityVariantVO> listVariants(String code);

    PersonalityVariantVO getVariant(String code, String variant);
}