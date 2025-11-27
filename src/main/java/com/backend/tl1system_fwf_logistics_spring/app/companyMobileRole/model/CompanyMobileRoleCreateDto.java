package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSectionSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyMobileRoleCreateDto(
        @NotBlank
        String companyMobileRoleCode,
        @NotNull
        String roleTitle,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus,

        List<CompanyMobileRoleSectionSaveDto> companyMobileRoleSections,
        List<UUID> deletedCompanyMobileRoleSectionIds
) {

}
