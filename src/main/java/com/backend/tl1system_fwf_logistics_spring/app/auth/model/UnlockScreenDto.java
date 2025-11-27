package com.backend.tl1system_fwf_logistics_spring.app.auth.model;


import jakarta.validation.constraints.NotBlank;

public record UnlockScreenDto(
        @NotBlank String password
) {
}
