package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record CompanyMobileRoleAuthoritySaveDto(
        UUID companyMobileRoleAuthorityId,
        @NotNull
        UUID companyMobileRoleSectionId,
        @NotNull
        UUID companySystemAuthorityId,

        Integer mainAuthorityStatus,
        Integer authorityOrder,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) {
}
