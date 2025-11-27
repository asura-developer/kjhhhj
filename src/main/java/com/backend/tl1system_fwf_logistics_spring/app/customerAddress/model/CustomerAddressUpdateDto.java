package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressUpdateDto(
        @NotNull
        UUID customerAddressId,
        @NotNull
        UUID customerId,
        @NotNull
        String addressTitle,
        @NotBlank
        String contactName,
        @NotBlank
        String contactPhone,
        String contactEmail,
        @NotNull
        String address,
        @NotNull
        UUID countryId,
        @NotNull
        UUID provinceId,
        @NotNull
        UUID districtId,
        UUID communeId,
        UUID villageId,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {

}
