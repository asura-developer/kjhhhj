package com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

@JsonIgnoreProperties(ignoreUnknown = true)
public record LogUserRequestCreateDto() {

}
