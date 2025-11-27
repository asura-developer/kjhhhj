package com.backend.tl1system_fwf_logistics_spring.app.fileManager.model;

import lombok.Builder;

import java.util.UUID;

@Builder
public record FileManagerDto(UUID fileManagerId,
                             String fileTitle,
                             String fileUrl,
                             String thumbnailUrl,
                             String fileType,
                             String fileExtension
) { }

