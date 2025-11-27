package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthoritySaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public record CompanyMobileRoleSectionCreateDto(
        @NotNull
        UUID companyMobileRoleSectionId,
        @NotBlank
        String sectionTitle,

        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,

        List<CompanyMobileRoleAuthoritySaveDto> companyMobileRoleAuthorities,
        List<UUID> deletedCompanyMobileRoleAuthorityIds
) {

}
