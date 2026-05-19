package com.lab16.module.search.controller;

import com.lab16.common.result.Result;
import com.lab16.module.search.service.SearchService;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * REST controller for search operations.
 */
@RestController
@RequestMapping("/api/search")
public class SearchController {

    private final SearchService searchService;

    public SearchController(SearchService searchService) {
        this.searchService = searchService;
    }

    /**
     * Handles the search flow for the API request.
     */
    @GetMapping
    public Result<Map<String, Object>> search(@RequestParam String keyword) {
        return Result.success(searchService.search(keyword));
    }
}
