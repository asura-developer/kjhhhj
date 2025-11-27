package com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerFileManagerUpdateDto(
        @NotNull
        UUID customerFileManagerId,
        @NotNull
        UUID customerId,
        @NotNull
        String fileTitle,
        String fileDescription,
        @NotNull
        UUID fileManagerId,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
