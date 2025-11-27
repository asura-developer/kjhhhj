package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatformSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemAuthorityUpdateDto(
        @NotNull
        UUID companySystemAuthorityId,
        String authorityTitle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        List<CompanySystemAuthorityPlatformSaveDto> companySystemAuthorityPlatforms,
        List<UUID> deletedCompanySystemAuthorityPlatformIds

){}
