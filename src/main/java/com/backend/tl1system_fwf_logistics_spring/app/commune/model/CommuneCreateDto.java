package com.backend.tl1system_fwf_logistics_spring.app.commune.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public record CommuneCreateDto(
        @NotNull
        UUID districtId,
        @NotBlank
        String communeCode,
        @NotBlank
        String communeShortCode,
        @NotBlank
        String communeTitle,
        String communeTitleNative,
        String communeTitleGoogle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {

}
