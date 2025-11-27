package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import java.util.List;
import java.util.UUID;

public record CustomerApproachStatusFileManagerDeleteDto(
     List<UUID> customerApproachStatusFileManagerIds
) {
}
