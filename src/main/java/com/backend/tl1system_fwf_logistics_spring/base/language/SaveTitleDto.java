package com.backend.tl1system_fwf_logistics_spring.base.language;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SaveTitleDto(
        @NotNull
        UUID parentId,
        List<TitleDto> languages
) {}
