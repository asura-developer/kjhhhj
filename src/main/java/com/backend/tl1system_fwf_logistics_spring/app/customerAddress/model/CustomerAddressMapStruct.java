package com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CustomerAddressMapStruct {

     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     CustomerAddress customerAddressSaveDtoToCustomerAddress(CustomerAddressSaveDto customerAddressSaveDto);

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     CustomerAddress customerAddressCreateDtoToCustomerAddress(CustomerAddressCreateDto customerAddressCreateDto);

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     CustomerAddress customerAddressUpdateDtoToCustomerAddress(CustomerAddressUpdateDto customerAddressUpdateDto);

}
