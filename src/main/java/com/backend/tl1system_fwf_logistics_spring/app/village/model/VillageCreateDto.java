package com.backend.tl1system_fwf_logistics_spring.app.village.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record VillageCreateDto(
        @NotNull
        UUID communeId,
        @NotBlank
        String villageCode,
        @NotBlank
        String villageShortCode,
        @NotBlank
        String villageTitle,
        String villageTitleNative,
        String villageTitleGoogle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {

}
