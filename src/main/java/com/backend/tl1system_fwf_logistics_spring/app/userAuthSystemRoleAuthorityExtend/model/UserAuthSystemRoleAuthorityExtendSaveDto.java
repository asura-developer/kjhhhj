package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRoleAuthorityExtend.model;

import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthSystemRoleAuthorityExtendSaveDto(
        UUID userAuthSystemRoleExtendId,
        @NotNull UUID companySystemAuthorityId,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
) { }
