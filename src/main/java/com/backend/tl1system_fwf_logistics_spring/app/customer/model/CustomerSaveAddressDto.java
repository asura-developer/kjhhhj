package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddressSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerSaveAddressDto(
        @NotNull
        UUID customerId,
        List<CustomerAddressSaveDto> customerAddresses,
        List<UUID> deletedCustomerAddressIds
) {}
