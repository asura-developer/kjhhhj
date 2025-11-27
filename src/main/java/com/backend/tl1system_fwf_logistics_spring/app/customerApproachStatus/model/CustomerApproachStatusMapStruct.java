package com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatus.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerApproachStatusFileManager.model.CustomerApproachStatusFileManagerMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CustomerApproachStatusFileManagerMapStruct.class})
public interface CustomerApproachStatusMapStruct {


     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "approachStatus.approachStatusId", source = "approachStatusId")
     CustomerApproachStatus customerApproachStatusCreateDtoToCustomerApproachStatus(CustomerApproachStatusCreateDto createDto);

     CustomerApproachStatus customerApproachStatusUpdateDtoToCustomerApproachStatus(CustomerApproachStatusUpdateDto updateDto);

}
