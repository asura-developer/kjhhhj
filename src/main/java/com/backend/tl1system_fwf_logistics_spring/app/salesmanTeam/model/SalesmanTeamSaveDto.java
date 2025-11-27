package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesmanTeamSaveDto(
        UUID salesmanTeamId,
        UUID salesmanId,
        String salesReferenceId,
        Integer enableStatus
) {}
