package com.backend.tl1system_fwf_logistics_spring.base.language;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record TitleFilterDto(
        @NotNull
        UUID parentId
) {}
