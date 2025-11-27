package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.Valid;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record CustomerAddressFilterDto(
                String search,
                List<String> customerAddressCodes,
                @Valid
                UUID customerId,
                String addressTitle,
                String contactName,
                String contactPhone,
                String contactEmail,
                String address,
                UUID countryId,
                UUID provinceId,
                UUID districtId,
                UUID communeId,
                UUID villageId,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting) {

}
