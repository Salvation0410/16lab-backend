package com.lab16.module.personality.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.common.exception.BusinessException;
import com.lab16.module.personality.entity.PersonalityType;
import com.lab16.module.personality.entity.PersonalityVariant;
import com.lab16.module.personality.mapper.PersonalityTypeMapper;
import com.lab16.module.personality.mapper.PersonalityVariantMapper;
import com.lab16.module.personality.service.PersonalityService;
import com.lab16.module.personality.vo.PersonalityCardVO;
import com.lab16.module.personality.vo.PersonalityDetailVO;
import com.lab16.module.personality.vo.PersonalityVariantVO;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * Service implementation for personality operations.
 */
@Service
public class PersonalityServiceImpl implements PersonalityService {

    private final PersonalityTypeMapper typeMapper;
    private final PersonalityVariantMapper variantMapper;

    public PersonalityServiceImpl(PersonalityTypeMapper typeMapper, PersonalityVariantMapper variantMapper) {
        this.typeMapper = typeMapper;
        this.variantMapper = variantMapper;
    }

    /**
     * Lists enabled.
     */
    @Override
    public List<PersonalityCardVO> listEnabled() {
        return typeMapper.selectList(new LambdaQueryWrapper<PersonalityType>()
                        .eq(PersonalityType::getStatus, "ENABLED")
                        .orderByAsc(PersonalityType::getSortOrder))
                .stream()
                .map(this::toCard)
                .toList();
    }

    /**
     * Returns by code.
     */
    @Override
    public PersonalityDetailVO getByCode(String code) {
        PersonalityType type = findType(code);
        PersonalityDetailVO vo = new PersonalityDetailVO();
        fillCard(vo, type);
        vo.setDescription(type.getDescription());
        vo.setStrengths(type.getStrengths());
        vo.setWeaknesses(type.getWeaknesses());
        vo.setSocialStyle(type.getSocialStyle());
        vo.setWorkStyle(type.getWorkStyle());
        vo.setRelationshipStyle(type.getRelationshipStyle());
        return vo;
    }

    /**
     * Lists variants.
     */
    @Override
    public List<PersonalityVariantVO> listVariants(String code) {
        PersonalityType type = findType(code);
        return variantMapper.selectList(new LambdaQueryWrapper<PersonalityVariant>()
                        .eq(PersonalityVariant::getPersonalityId, type.getId())
                        .eq(PersonalityVariant::getStatus, "ENABLED")
                        .orderByAsc(PersonalityVariant::getVariant))
                .stream()
                .map(this::toVariant)
                .toList();
    }

    /**
     * Returns variant.
     */
    @Override
    public PersonalityVariantVO getVariant(String code, String variant) {
        PersonalityType type = findType(code);
        PersonalityVariant entity = variantMapper.selectOne(new LambdaQueryWrapper<PersonalityVariant>()
                .eq(PersonalityVariant::getPersonalityId, type.getId())
                .eq(PersonalityVariant::getVariant, variant.toUpperCase())
                .eq(PersonalityVariant::getStatus, "ENABLED"));
        if (entity == null) {
            throw new BusinessException("人格细分不存在");
        }
        return toVariant(entity);
    }

    /**
     * Handles the find type flow.
     */
    private PersonalityType findType(String code) {
        PersonalityType type = typeMapper.selectOne(new LambdaQueryWrapper<PersonalityType>()
                .eq(PersonalityType::getCode, code.toUpperCase())
                .eq(PersonalityType::getStatus, "ENABLED"));
        if (type == null) {
            throw new BusinessException("人格类型不存在");
        }
        return type;
    }

    /**
     * Converts data to card.
     */
    private PersonalityCardVO toCard(PersonalityType type) {
        PersonalityCardVO vo = new PersonalityCardVO();
        fillCard(vo, type);
        return vo;
    }

    /**
     * Fills card.
     */
    private void fillCard(PersonalityCardVO vo, PersonalityType type) {
        vo.setId(type.getId());
        vo.setCode(type.getCode());
        vo.setNameCn(type.getNameCn());
        vo.setGroupName(type.getGroupName());
        vo.setSummary(type.getSummary());
        vo.setCoverUrl(type.getCoverUrl());
        vo.setCommunityId(type.getCommunityId());
    }

    /**
     * Converts data to variant.
     */
    private PersonalityVariantVO toVariant(PersonalityVariant entity) {
        PersonalityVariantVO vo = new PersonalityVariantVO();
        vo.setId(entity.getId());
        vo.setVariant(entity.getVariant());
        vo.setCode(entity.getCode());
        vo.setSummary(entity.getSummary());
        vo.setDescription(entity.getDescription());
        vo.setPressureStyle(entity.getPressureStyle());
        vo.setDecisionStyle(entity.getDecisionStyle());
        vo.setGrowthAdvice(entity.getGrowthAdvice());
        return vo;
    }
}
