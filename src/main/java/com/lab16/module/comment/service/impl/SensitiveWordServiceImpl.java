package com.lab16.module.comment.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lab16.module.comment.entity.SensitiveWord;
import com.lab16.module.comment.mapper.SensitiveWordMapper;
import com.lab16.module.comment.service.SensitiveWordService;
import java.util.List;
import org.springframework.stereotype.Service;

/**
 * 实现敏感词相关业务逻辑的服务类。
 */
@Service
public class SensitiveWordServiceImpl implements SensitiveWordService {

    private final SensitiveWordMapper sensitiveWordMapper;

    public SensitiveWordServiceImpl(SensitiveWordMapper sensitiveWordMapper) {
        this.sensitiveWordMapper = sensitiveWordMapper;
    }

    /**
     * 识别命中的敏感词列表。
     */
    @Override
    public List<String> hitWords(String content) {
        if (content == null || content.isBlank()) {
            return List.of();
        }
        return sensitiveWordMapper.selectList(new LambdaQueryWrapper<SensitiveWord>().eq(SensitiveWord::getStatus, "ENABLED"))
                .stream()
                .map(SensitiveWord::getWord)
                .filter(content::contains)
                .toList();
    }
}