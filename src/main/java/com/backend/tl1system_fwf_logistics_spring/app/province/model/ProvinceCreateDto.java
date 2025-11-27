package com.backend.tl1system_fwf_logistics_spring.app.province.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public record ProvinceCreateDto(

        @NotNull
        UUID countryId,
        @NotBlank
        String provinceCode,
        @NotBlank
        String provinceShortCode,
        @NotBlank
        String provinceTitle,
        String provinceTitleNative,
        String provinceTitleGoogle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {

}
