package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BranchPaymentGatewayMapStruct {

     @Mapping(target = "companyPaymentGateway.companyPaymentGatewayId", source = "companyPaymentGatewayId")
     BranchPaymentGateway branchPaymentGatewaySaveDtoToBranchPaymentGateway(BranchPaymentGatewaySaveDto branchPaymentGatewaySaveDto);
}
