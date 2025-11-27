package com.backend.tl1system_fwf_logistics_spring.app.shippingService.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShippingServiceCreateDto() {

}
