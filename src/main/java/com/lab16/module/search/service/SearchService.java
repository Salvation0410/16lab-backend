package com.lab16.module.search.service;

import java.util.Map;

/**
 * Service contract for search operations.
 */
public interface SearchService {

    Map<String, Object> search(String keyword);
}
