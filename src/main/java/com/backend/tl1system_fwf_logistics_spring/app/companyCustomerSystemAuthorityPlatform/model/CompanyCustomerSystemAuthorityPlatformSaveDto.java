package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyCustomerSystemAuthorityPlatformSaveDto(
        UUID companyCustomerSystemAuthorityPlatformId,
        String authorityPlatformCode,
        String title,
        String subtitle,
        String functionCode,
        String functionData,
        String icon,
        String iconUrl,
        String image,
        String imageUrl,
        Integer enableStatus,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) {}
