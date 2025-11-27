package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerFileManagerSaveDto(
        UUID customerFileManagerId,
        String fileTitle,
        String fileDescription,
        UUID fileManagerId
) {}
