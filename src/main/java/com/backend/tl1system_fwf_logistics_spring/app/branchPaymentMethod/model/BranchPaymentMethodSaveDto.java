package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchPaymentMethodSaveDto(
        UUID branchPaymentMethodId,
        @NotNull
        UUID companyPaymentMethodId,
        Integer primaryStatus) {
}
