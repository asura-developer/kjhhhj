package com.backend.tl1system_fwf_logistics_spring.app.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record GenerateSecretKeyDto(
        @NotBlank
        String value) {}
