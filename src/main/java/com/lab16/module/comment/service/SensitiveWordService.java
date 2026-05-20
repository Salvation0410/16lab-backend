package com.lab16.module.comment.service;

import java.util.List;

/**
 * 定义敏感词相关业务能力的服务接口。
 */
public interface SensitiveWordService {

    List<String> hitWords(String content);
}