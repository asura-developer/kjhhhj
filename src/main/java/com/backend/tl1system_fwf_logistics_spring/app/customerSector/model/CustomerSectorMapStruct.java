package com.backend.tl1system_fwf_logistics_spring.app.customerSector.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerSectorMapStruct {

     CustomerSector customerSectorCreateDtoToCustomerSector(CustomerSectorCreateDto createDto);

     CustomerSector customerSectorUpdateDtoToCustomerSector(CustomerSectorUpdateDto updateDto);

}
