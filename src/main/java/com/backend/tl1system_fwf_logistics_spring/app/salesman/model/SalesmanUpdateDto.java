package com.backend.tl1system_fwf_logistics_spring.app.salesman.model;
import com.fasterxml.jackson.annotation.JsonFormat;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.time.LocalDateTime;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record SalesmanUpdateDto(
        @NotNull
        UUID salesmanId,
        @NotNull
        UUID salesmanTypeId,
        @NotNull
        UUID userAuthId,
        Integer enableStatus,
        @NotNull
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime activeAt,
        @JsonFormat(pattern="yyyy-MM-dd HH:mm:ss")
        LocalDateTime expireAt
        ) {

}
