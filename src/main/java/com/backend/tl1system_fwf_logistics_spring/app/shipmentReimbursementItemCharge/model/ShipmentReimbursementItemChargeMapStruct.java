package com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentReimbursementItemChargeMapStruct {

     ShipmentReimbursementItemCharge shipmentReimbursementItemChargeCreateDtoToShipmentReimbursementItemCharge(ShipmentReimbursementItemChargeCreateDto createDto);

     ShipmentReimbursementItemCharge shipmentReimbursementItemChargeUpdateDtoToShipmentReimbursementItemCharge(ShipmentReimbursementItemChargeUpdateDto updateDto);

     @Mapping(target = "quote.quoteId", source = "quoteId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     @Mapping(target = "chargeableOption.chargeableOptionId", source = "chargeableOptionId")
     @Mapping(target = "itemChargeType.itemChargeTypeId", source = "itemChargeTypeId")
     ShipmentReimbursementItemCharge shipmentReimbursementItemChargeSaveDtoToShipmentReimbursementItemCharge(ShipmentReimbursementItemChargeSaveDto saveDto);

}
