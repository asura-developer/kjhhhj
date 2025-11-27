package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManagerSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record CustomerApproachStatusCreateDto(
        UUID customerId,
        UUID approachStatusId,
        List<CustomerApproachStatusFileManagerSaveDto> customerApproachStatusFileManagers,
        List<UUID> deletedCustomerApproachStatusFileManagerIds
) {}
