package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import java.util.UUID;

public record CustomerApproachStatusFileManagerSaveDto(
        UUID customerApproachStatusFileManagerId,
        String fileTitle,
        String fileDescription,
        UUID fileManagerId
) {}
