package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record CompanyBranchTypeDetailDto( @NotNull UUID companyBranchTypeId ) {

}
