package com.backend.tl1system_fwf_logistics_spring.app.commodity.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CommodityUpdateDto(
        @NotNull UUID commodityId,
        @NotNull
        String commodityCode,
        @NotNull
        UUID commodityTypeId,
        @NotNull
        String commodityTitle,
        String commodityIconUrl,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
