package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSectionSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

public record CompanyMobileRoleUpdateDto(
        @NotNull
        UUID companyMobileRoleId,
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
