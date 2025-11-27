package com.backend.tl1system_fwf_logistics_spring.app.branch.model;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrencyMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentGateway.model.BranchPaymentGatewayMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.branchPaymentMethod.model.BranchPaymentMethodMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = { BranchCurrencyMapStruct.class, BranchPaymentMethodMapStruct.class, BranchPaymentGatewayMapStruct.class})
public interface BranchMapStruct {

    @Mapping(target = "subCompany.subCompanyId", source = "subCompanyId")
    @Mapping(target = "companyBranchType.companyBranchTypeId", source = "companyBranchTypeId")
    @Mapping(target = "branchImage.fileManagerId", source = "branchImageId")
    @Mapping(target = "country.countryId", source = "countryId")
    @Mapping(target = "province.provinceId", source = "provinceId")
    @Mapping(target = "district.districtId", source = "districtId")
    @Mapping(target = "commune.communeId", source = "communeId")
    Branch branchCreateDtoToBranch(BranchCreateDto branchCreateDto);

    @Mapping(target = "subCompany.subCompanyId", source = "subCompanyId")
    @Mapping(target = "companyBranchType.companyBranchTypeId", source = "companyBranchTypeId")
    @Mapping(target = "branchImage.fileManagerId", source = "branchImageId")
    @Mapping(target = "country.countryId", source = "countryId")
    @Mapping(target = "province.provinceId", source = "provinceId")
    @Mapping(target = "district.districtId", source = "districtId")
    @Mapping(target = "commune.communeId", source = "communeId")
    Branch branchUpdateDtoToBranch(BranchUpdateDto branchUpdateDto);

}
