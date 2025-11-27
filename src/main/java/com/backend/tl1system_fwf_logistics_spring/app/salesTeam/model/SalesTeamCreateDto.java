package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeamSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesTeamCreateDto(
        @NotNull
        UUID salesGroupId,
        @NotBlank
        String salesTeamCode,
        @NotBlank
        String salesTeamTitle,
        List<SalesmanTeamSaveDto> salesmanTeams,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
