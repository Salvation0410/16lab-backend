package com.lab16.module.file.controller;

import com.lab16.common.result.Result;
import com.lab16.module.file.service.FileService;
import java.util.Map;

import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;

/**
 * REST controller for file operations.
 */
@RestController
@RequestMapping("/api/files")
public class FileController {

    private final FileService fileService;

    public FileController(FileService fileService) {
        this.fileService = fileService;
    }

    /**
     * Handles the upload flow for the API request.
     */
    @PostMapping("/upload")
    public Result<Map<String, String>> upload(@RequestParam MultipartFile file, @RequestParam(defaultValue = "common") String folder) {
        return Result.success(Map.of("url", fileService.upload(file, folder)));
    }

    /**
     * Handles the avatar flow for the API request.
     */
    @PostMapping("/upload/avatar")
    public Result<Map<String, String>> avatar(@RequestParam MultipartFile file) {
        return Result.success(Map.of("url", fileService.upload(file, "avatar")));
    }

    /**
     * Handles the post image flow for the API request.
     */
    @PostMapping("/upload/post-image")
    public Result<Map<String, String>> postImage(@RequestParam MultipartFile file) {
        return Result.success(Map.of("url", fileService.upload(file, "post")));
    }
}
