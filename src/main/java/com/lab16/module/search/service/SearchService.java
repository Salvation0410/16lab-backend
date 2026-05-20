package com.lab16.module.search.service;

import java.util.Map;

/**
 * 定义搜索相关业务能力的服务接口。
 */
public interface SearchService {

    Map<String, Object> search(String keyword);
}