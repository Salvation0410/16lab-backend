package com.lab16.module.file.service;

import org.springframework.web.multipart.MultipartFile;

/**
 * 定义文件相关业务能力的服务接口。
 */
public interface FileService {

    String upload(MultipartFile file, String folder);
}