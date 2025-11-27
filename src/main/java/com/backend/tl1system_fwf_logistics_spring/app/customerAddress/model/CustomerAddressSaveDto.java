package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressSaveDto(
        UUID customerAddressId,
        Integer primaryStatus,
        String contactName,
        String contactPhone,
        String contactEmail,
        UUID countryId,
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        UUID villageId,
        String address
) {

}
