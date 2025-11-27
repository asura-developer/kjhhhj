package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerFileManagerCreateDto(
        @NotNull
        UUID customerId,
        List<CustomerFileManagerSaveDto> customerFileManagers
) {}
