package com.backend.tl1system_fwf_logistics_spring.app.fileManager.service;

import com.backend.tl1system_fwf_logistics_spring.app.fileManager.model.FileManagerDto;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface FileManagerService {

    FileManagerDto base64Upload(Headers headers, String base64, Integer uploadThumbnailStatus);
    List<FileManagerDto> base64Upload(Headers headers, List<String> arrBase64, Integer uploadThumbnailStatus);

    FileManagerDto ossBase64Upload(Headers headers, String base64, Integer uploadThumbnailStatus);
    List<FileManagerDto> ossBase64Upload(Headers headers, List<String> arrBase64, Integer uploadThumbnailStatus);

    List<FileManagerDto> formUpload(Headers headers, List<MultipartFile> files, Integer uploadThumbnailStatus);
    FileManagerDto formUpload(Headers headers, MultipartFile file, Integer uploadThumbnailStatus);

    List<FileManagerDto> ossFormUpload(Headers headers, List<MultipartFile> files, Integer uploadThumbnailStatus);
    FileManagerDto ossFormUpload(Headers headers, MultipartFile file, Integer uploadThumbnailStatus);
}

