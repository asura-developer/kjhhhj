package com.backend.tl1system_fwf_logistics_spring.app.quote.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record QuoteBillFilterDto(
                List<UUID> quoteIds
) {}
