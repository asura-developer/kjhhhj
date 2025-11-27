package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;
@JsonIgnoreProperties(ignoreUnknown = true)
public record BranchCurrencySaveDto(UUID branchCurrencyId,
                                    @NotNull
                                    UUID currencyId,
                                    Integer primaryStatus) {
}
