package com.lab16.module.comment.service;

import java.util.List;

/**
 * Service contract for sensitive word operations.
 */
public interface SensitiveWordService {

    List<String> hitWords(String content);
}
