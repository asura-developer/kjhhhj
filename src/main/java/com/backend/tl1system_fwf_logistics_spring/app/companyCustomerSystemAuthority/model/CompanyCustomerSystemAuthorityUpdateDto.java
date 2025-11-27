package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatformSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyCustomerSystemAuthorityUpdateDto(
        @NotNull
        UUID companyCustomerSystemAuthorityId,
        String authorityTitle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        List<CompanyCustomerSystemAuthorityPlatformSaveDto> companyCustomerSystemAuthorityPlatforms,
        List<UUID> deletedCompanyCustomerSystemAuthorityPlatformIds
) {}
