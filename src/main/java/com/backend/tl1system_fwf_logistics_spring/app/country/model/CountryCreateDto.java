package com.backend.tl1system_fwf_logistics_spring.app.country.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public record CountryCreateDto(
        @NotBlank
        String countryCode,
        @NotBlank
        String countryShortCode,
        @NotBlank
        String countryTitle,
        String countryTitleNative,
        String countryTitleGoogle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {

}
