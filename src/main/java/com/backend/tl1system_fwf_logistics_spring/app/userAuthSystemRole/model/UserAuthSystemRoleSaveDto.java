package com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthSystemRoleSaveDto(
        UUID userAuthSystemRoleId,
        UUID companySystemRoleId
) { }
