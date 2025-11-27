package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemRoleAuthority.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyCustomerSystemRoleAuthorityDetailDto( @NotNull UUID companyCustomerSystemRoleAuthorityId ) {

}
