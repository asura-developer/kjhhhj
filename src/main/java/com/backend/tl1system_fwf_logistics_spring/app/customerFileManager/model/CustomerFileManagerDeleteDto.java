package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;

import java.util.List;
import java.util.UUID;

public record CustomerFileManagerDeleteDto(
        List<UUID> customerFileManagerIds
) {}
