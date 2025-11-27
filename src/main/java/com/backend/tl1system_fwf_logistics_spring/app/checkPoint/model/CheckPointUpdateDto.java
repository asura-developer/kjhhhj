package com.backend.tl1system_fwf_logistics_spring.app.checkPoint.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CheckPointUpdateDto(
        @NotNull
        UUID checkPointId,
        String checkPointStatusCode,
        @NotBlank
        String checkPointTitle,
        String nextWordTitle,
        Integer pushNotificationStatus,
        String notificationTitle,
        String notificationMessage,
        String iconUrl,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
