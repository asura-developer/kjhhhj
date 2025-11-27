package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model;


import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotNull;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanySystemRoleDetailFilterDto(@NotNull UUID companySystemRoleId) {
}
