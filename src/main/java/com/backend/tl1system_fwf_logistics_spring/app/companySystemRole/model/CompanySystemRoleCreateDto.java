package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthoritySaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemRoleCreateDto(
        @NotBlank
        String companySystemRoleCode,
        @NotBlank
        String roleTitle,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        @NotNull
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,
        List<CompanySystemRoleAuthoritySaveDto> companySystemRoleAuthorities,
        List<UUID> deletedCompanySystemRoleAuthorityIds

) {
}
