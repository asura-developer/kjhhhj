package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeamSaveDto;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesTeamUpdateDto(
        @NotNull
        UUID salesTeamId,
        @NotNull
        UUID salesGroupId,
        @NotBlank
        String salesTeamTitle,
        List<SalesmanTeamSaveDto> salesmanTeams,
        List<UUID> deletedSalesmanTeamIds,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
