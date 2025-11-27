package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerAddressDetailDto( @NotNull UUID customerAddressId ) {}
