package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface BranchCurrencyMapStruct {
    @Mapping(target = "currency.currencyId", source = "currencyId")
    BranchCurrency branchCurrencySaveDtoToBranchCurrency(BranchCurrencySaveDto currencySaveDto);
}
