package com.lab16.module.personality.service;

import com.lab16.module.personality.vo.PersonalityCardVO;
import com.lab16.module.personality.vo.PersonalityDetailVO;
import com.lab16.module.personality.vo.PersonalityVariantVO;
import java.util.List;

/**
 * Service contract for personality operations.
 */
public interface PersonalityService {

    List<PersonalityCardVO> listEnabled();

    PersonalityDetailVO getByCode(String code);

    List<PersonalityVariantVO> listVariants(String code);

    PersonalityVariantVO getVariant(String code, String variant);
}
