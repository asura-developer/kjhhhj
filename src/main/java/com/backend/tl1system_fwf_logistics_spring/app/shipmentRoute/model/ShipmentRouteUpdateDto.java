package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentRouteUpdateDto(@NotNull UUID shipmentRouteId) {

}
