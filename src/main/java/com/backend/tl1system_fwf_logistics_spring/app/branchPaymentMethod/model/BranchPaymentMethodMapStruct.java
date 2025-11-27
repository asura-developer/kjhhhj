package com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BranchPaymentMethodMapStruct {

     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     BranchPaymentMethod branchPaymentMethodSaveDtoToBranchPaymentMethod(BranchPaymentMethodSaveDto branchPaymentMethodSaveDto);
}
