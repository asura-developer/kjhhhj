package com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CurrencyRateMapStruct {

     CurrencyRate currencyRateCreateDtoToCurrencyRate(CurrencyRateCreateDto createDto);

     CurrencyRate currencyRateUpdateDtoToCurrencyRate(CurrencyRateUpdateDto updateDto);

}
