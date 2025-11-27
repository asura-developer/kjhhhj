package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record UserAuthLoginHistoryDetailDto( @NotNull UUID userAuthLoginHistoryId ) {

}
