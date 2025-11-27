package com.backend.tl1system_fwf_logistics_spring.app.userAuthMobileRole.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthMobileRoleSaveDto(
        UUID userAuthMobileRoleId,
        UUID companyMobileRoleId,
        Integer primaryStatus
) { }
