package com.backend.tl1system_fwf_logistics_spring.app.salesman.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import lombok.Builder;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
@Builder
public record SalesmanFilterDto(
                String search,
                List<UUID> companyIds,
                List<UUID> subCompanyIds,
                List<UUID> salesTeamIds,
                List<UUID> salesmanTypeIds,
                List<String> accountNumbers,
                List<UUID> userAuthIds,
                List<UUID> excludeSalesmanIds,
                Integer showTeamStatus,
                Integer inAuthStatus,
                Integer activeStatus,
                Integer enableStatus,
                Integer operationStatus,
                List<String> requestFields,
                List<Map<String, String>> sorting,

                // EXPORT FILE
                String fileName,
                Integer exportFileStatus, // 1 = CSV, 2 = EXCEL, 3 = PDF
                Integer exportDestinationStatus // 1=Drop File, 2=Drop File with Password, 3=Send to Mail, 4=Send to Telegram
) {

}
