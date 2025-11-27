package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record BranchCurrencyDetailDto( @NotNull UUID branchCurrencyId ) {

}
