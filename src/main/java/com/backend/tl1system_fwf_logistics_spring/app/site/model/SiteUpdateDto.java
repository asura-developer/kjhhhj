package com.backend.tl1system_fwf_logistics_spring.app.site.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SiteUpdateDto(
        @NotNull UUID siteId,
        @NotNull
        UUID subCompanyId,
        UUID branchId,
        @NotNull
        UUID companySiteTypeId,
        @NotNull
        String siteCode,
        @NotNull
        String siteTitle,
        String postalCode,
        String contactPerson,
        String contactPhone,
        String siteAddress,
        @NotNull
        UUID countryId,
        @NotNull
        UUID provinceId,
        UUID districtId,
        UUID communeId,
        UUID villageId,
        Double latitude,
        Double longitude,
        String timezone,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt,
        Integer enableStatus
) {}
