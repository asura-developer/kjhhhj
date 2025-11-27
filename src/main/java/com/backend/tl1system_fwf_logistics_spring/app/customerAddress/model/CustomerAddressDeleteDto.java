package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressDeleteDto(
        @NotNull
        UUID customerId,
        @NotNull
        List<UUID> customerAddressIds) {}
