package com.backend.tl1system_fwf_logistics_spring.app.country.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface CountryMapStruct {

     Country countryCreateDtoToCountry(CountryCreateDto countryCreateDto);

     Country countryUpdateDtoToCountry(CountryUpdateDto countryUpdateDto);

}
