package com.backend.tl1system_fwf_logistics_spring.app.customer.model;

import com.backend.tl1system_fwf_logistics_spring.app.customerAddress.model.CustomerAddressMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.customerFileManager.model.CustomerFileManagerMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {CustomerAddressMapStruct.class, CustomerFileManagerMapStruct.class})
public interface CustomerMapStruct {

     @Mapping(target = "companyCustomerPlatform.companyCustomerPlatformId", source = "companyCustomerPlatformId")
     @Mapping(target = "customerCategory.customerCategoryId", source = "customerCategoryId")
     @Mapping(target = "companyCustomerType.companyCustomerTypeId", source = "companyCustomerTypeId")
     @Mapping(target = "customerSector.customerSectorId", source = "customerSectorId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "parentCustomer.customerId", source = "parentCustomerId")
     Customer customerCreateDtoToCustomer(CustomerCreateDto customerCreateDto);

     @Mapping(target = "companyCustomerPlatform.companyCustomerPlatformId", source = "companyCustomerPlatformId")
     @Mapping(target = "customerCategory.customerCategoryId", source = "customerCategoryId")
     @Mapping(target = "companyCustomerType.companyCustomerTypeId", source = "companyCustomerTypeId")
     @Mapping(target = "customerSector.customerSectorId", source = "customerSectorId")
     @Mapping(target = "branch.branchId", source = "branchId")
     @Mapping(target = "operationBranch.branchId", source = "operationBranchId")
     @Mapping(target = "country.countryId", source = "countryId")
     @Mapping(target = "province.provinceId", source = "provinceId")
     @Mapping(target = "district.districtId", source = "districtId")
     @Mapping(target = "commune.communeId", source = "communeId")
     @Mapping(target = "village.villageId", source = "villageId")
     @Mapping(target = "salesmanTeam.salesmanTeamId", source = "salesmanTeamId")
     @Mapping(target = "parentCustomer.customerId", source = "parentCustomerId")
     Customer customerUpdateDtoToCustomer(CustomerUpdateDto customerUpdateDto);

     Customer customerSaveAddressDtoToCustomer(CustomerSaveAddressDto customerSaveAddressDto);
}
