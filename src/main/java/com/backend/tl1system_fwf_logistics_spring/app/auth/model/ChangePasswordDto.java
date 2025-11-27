package com.backend.tl1system_fwf_logistics_spring.app.auth.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ChangePasswordDto(@NotBlank String refreshToken,
                                @NotBlank String currentPassword,
                                @NotBlank
                                String newPassword,
                                Integer terminateTokenStatus,
                                Integer keepLoginStatus,
                                Double latitude,
                                Double longitude) {
}
