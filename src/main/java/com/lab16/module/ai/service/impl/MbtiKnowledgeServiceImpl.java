package com.lab16.module.ai.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.module.ai.service.MbtiKnowledgeService;
import com.lab16.module.personality.entity.PersonalityType;
import com.lab16.module.personality.entity.PersonalityVariant;
import com.lab16.module.personality.mapper.PersonalityTypeMapper;
import com.lab16.module.personality.mapper.PersonalityVariantMapper;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

/**
 * Service implementation for mbti knowledge operations.
 */
@Service
public class MbtiKnowledgeServiceImpl implements MbtiKnowledgeService {

    private final PersonalityTypeMapper typeMapper;
    private final PersonalityVariantMapper variantMapper;

    public MbtiKnowledgeServiceImpl(PersonalityTypeMapper typeMapper, PersonalityVariantMapper variantMapper) {
        this.typeMapper = typeMapper;
        this.variantMapper = variantMapper;
    }

    /**
     * Builds knowledge context.
     */
    @Override
    public String buildKnowledgeContext(String mbti) {
        if (!StringUtils.hasText(mbti)) {
            return "";
        }
        String typeCode = normalizeType(mbti);
        PersonalityType type = typeMapper.selectOne(new LambdaQueryWrapper<PersonalityType>()
                .eq(PersonalityType::getCode, typeCode)
                .eq(PersonalityType::getStatus, "ENABLED")
                .last("limit 1"));
        if (type == null) {
            return "";
        }
        List<PersonalityVariant> variants = variantMapper.selectList(new LambdaQueryWrapper<PersonalityVariant>()
                .eq(PersonalityVariant::getPersonalityId, type.getId())
                .eq(PersonalityVariant::getStatus, "ENABLED")
                .orderByAsc(PersonalityVariant::getVariant));

        StringBuilder builder = new StringBuilder();
        builder.append("本地人格资料：\n");
        appendLine(builder, "人格", type.getCode() + " " + nullToEmpty(type.getNameCn()));
        appendLine(builder, "分组", type.getGroupName());
        appendLine(builder, "概述", type.getSummary());
        appendLine(builder, "优势", type.getStrengths());
        appendLine(builder, "可能短板", type.getWeaknesses());
        appendLine(builder, "社交风格", type.getSocialStyle());
        appendLine(builder, "工作风格", type.getWorkStyle());
        appendLine(builder, "关系风格", type.getRelationshipStyle());
        for (PersonalityVariant variant : variants) {
            builder.append("- ").append(type.getCode()).append("-").append(variant.getVariant()).append("：");
            builder.append(nullToEmpty(variant.getSummary()));
            if (StringUtils.hasText(variant.getGrowthAdvice())) {
                builder.append(" 成长建议：").append(variant.getGrowthAdvice());
            }
            builder.append("\n");
        }
        return builder.toString();
    }

    /**
     * Handles the normalize type flow.
     */
    private String normalizeType(String mbti) {
        return mbti.toUpperCase().replace("-A", "").replace("-T", "");
    }

    /**
     * Handles the append line flow.
     */
    private void appendLine(StringBuilder builder, String label, String value) {
        if (StringUtils.hasText(value)) {
            builder.append("- ").append(label).append("：").append(value).append("\n");
        }
    }

    /**
     * Handles the null to empty flow.
     */
    private String nullToEmpty(String value) {
        return value == null ? "" : value;
    }
}
