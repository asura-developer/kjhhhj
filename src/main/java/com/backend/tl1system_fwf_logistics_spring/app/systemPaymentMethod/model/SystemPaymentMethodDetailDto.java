package com.backend.tl1system_fwf_logistics_spring.app.systemPaymentMethod.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SystemPaymentMethodDetailDto( @NotNull UUID systemPaymentMethodId ) {

}
