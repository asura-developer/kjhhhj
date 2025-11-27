package com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentItemChargeMapStruct {

     ShipmentItemCharge shipmentItemChargeCreateDtoToShipmentItemCharge(ShipmentItemChargeCreateDto createDto);

     ShipmentItemCharge shipmentItemChargeUpdateDtoToShipmentItemCharge(ShipmentItemChargeUpdateDto updateDto);

     @Mapping(target = "quote.quoteId", source = "quoteId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     @Mapping(target = "chargeableOption.chargeableOptionId", source = "chargeableOptionId")
     @Mapping(target = "itemChargeType.itemChargeTypeId", source = "itemChargeTypeId")
     ShipmentItemCharge shipmentItemChargeSaveDtoToShipmentItemCharge(ShipmentItemChargeSaveDto saveDto);

}
