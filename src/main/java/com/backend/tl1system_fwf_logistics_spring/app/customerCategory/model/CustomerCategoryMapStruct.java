package com.backend.tl1system_fwf_logistics_spring.app.customerCategory.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerCategoryMapStruct {

     CustomerCategory customerCategoryCreateDtoToCustomerCategory(CustomerCategoryCreateDto createDto);

     CustomerCategory customerCategoryUpdateDtoToCustomerCategory(CustomerCategoryUpdateDto updateDto);

}
