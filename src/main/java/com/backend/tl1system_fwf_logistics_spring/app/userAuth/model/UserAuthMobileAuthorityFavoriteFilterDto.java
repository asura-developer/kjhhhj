package com.backend.tl1system_fwf_logistics_spring.app.userAuth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthMobileAuthorityFavoriteFilterDto(
        @NotBlank
        String platformCode
) {}
