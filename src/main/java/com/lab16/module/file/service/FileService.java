package com.lab16.module.file.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * Service contract for file operations.
 */
public interface FileService {

    String upload(MultipartFile file, String folder);
}
