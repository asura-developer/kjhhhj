package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface QuoteItemChargeMapStruct {

     QuoteItemCharge quoteItemChargeCreateDtoToQuoteItemCharge(QuoteItemChargeCreateDto createDto);

     QuoteItemCharge quoteItemChargeUpdateDtoToQuoteItemCharge(QuoteItemChargeUpdateDto updateDto);

     @Mapping(target = "itemChargeType.itemChargeTypeId", source = "itemChargeTypeId")
     @Mapping(target = "chargeableOption.chargeableOptionId", source = "chargeableOptionId")
     QuoteItemCharge quoteItemChargeSaveDtoToQuoteItemCharge(QuoteItemChargeSaveDto saveDto);

}
