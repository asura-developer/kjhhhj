package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model;

import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerApproachStatusFileManagerDetailDto( @NotNull UUID customerApproachStatusFileManagerId ) {

}
