package com.backend.tl1system_fwf_logistics_spring.app.subCompany.model;

import jakarta.validation.constraints.NotNull;

import java.util.UUID;

public record SubCompanyDetailDto( @NotNull UUID subCompanyId ) {

}
