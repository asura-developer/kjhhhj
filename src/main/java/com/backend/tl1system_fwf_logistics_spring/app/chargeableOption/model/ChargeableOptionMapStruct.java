package com.backend.tl1system_fwf_logistics_spring.app.chargeableOption.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ChargeableOptionMapStruct {

     ChargeableOption chargeableOptionCreateDtoToChargeableOption(ChargeableOptionCreateDto createDto);

     ChargeableOption chargeableOptionUpdateDtoToChargeableOption(ChargeableOptionUpdateDto updateDto);

}
