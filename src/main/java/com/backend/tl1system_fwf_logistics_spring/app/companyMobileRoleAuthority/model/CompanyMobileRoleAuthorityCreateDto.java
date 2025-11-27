package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSectionSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyMobileRoleAuthorityCreateDto(
        @NotBlank
        String companyMobileRoleCode,
        @NotBlank
        String roleTitle,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        @NotNull
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,

        List<CompanyMobileRoleSectionSaveDto> companyMobileRoleSections,
        List<UUID> deletedCompanyMobileRoleSectionIds
) {

}
