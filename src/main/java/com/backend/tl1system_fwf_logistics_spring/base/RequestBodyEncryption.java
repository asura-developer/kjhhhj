package com.backend.tl1system_fwf_logistics_spring.base;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record RequestBodyEncryption(@NotBlank String data) {
}
