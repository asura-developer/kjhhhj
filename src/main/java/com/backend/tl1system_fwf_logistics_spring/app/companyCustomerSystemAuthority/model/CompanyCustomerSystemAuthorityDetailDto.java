package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CompanyCustomerSystemAuthorityDetailDto( @NotNull UUID companyCustomerSystemAuthorityId ) {

}
