package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRoleAuthorityExtend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

public record UserAuthMobileRoleAuthorityExtendSaveDto(
        UUID userAuthMobileRoleExtendId,
        @NotNull UUID companySystemAuthorityId,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) { }
