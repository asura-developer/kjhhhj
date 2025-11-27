package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;


import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainerMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentItemCharge.model.ShipmentItemChargeMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentReimbursementItemCharge.model.ShipmentReimbursementItemChargeMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRouteMapStruct;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring", uses = {
        ShipmentContainerMapStruct.class,
        ShipmentRouteMapStruct.class,
        ShipmentItemChargeMapStruct.class,
        ShipmentReimbursementItemChargeMapStruct.class,
})
public interface ShipmentMapStruct {

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "shippingService.shippingServiceId", source = "shippingServiceId")
     @Mapping(target = "shippingTermStatus.shippingTermStatusId", source = "shippingTermStatusId")
     @Mapping(target = "incoterm.incotermId", source = "incotermId")
     @Mapping(target = "shipperCountry.countryId", source = "shipperCountryId")
     @Mapping(target = "shipperProvince.provinceId", source = "shipperProvinceId")
     @Mapping(target = "shipperDistrict.districtId", source = "shipperDistrictId")
     @Mapping(target = "shipperCommune.communeId", source = "shipperCommuneId")
     @Mapping(target = "shipperVillage.villageId", source = "shipperVillageId")
     @Mapping(target = "consigneeCountry.countryId", source = "consigneeCountryId")
     @Mapping(target = "consigneeProvince.provinceId", source = "consigneeProvinceId")
     @Mapping(target = "consigneeDistrict.districtId", source = "consigneeDistrictId")
     @Mapping(target = "consigneeCommune.communeId", source = "consigneeCommuneId")
     @Mapping(target = "consigneeVillage.villageId", source = "consigneeVillageId")
     @Mapping(target = "placeOfReceiptCountry.countryId", source = "placeOfReceiptCountryId")
     @Mapping(target = "placeOfReceiptProvince.provinceId", source = "placeOfReceiptProvinceId")
     @Mapping(target = "placeOfReceiptDistrict.districtId", source = "placeOfReceiptDistrictId")
     @Mapping(target = "placeOfReceiptCommune.communeId", source = "placeOfReceiptCommuneId")
     @Mapping(target = "placeOfReceiptVillage.villageId", source = "placeOfReceiptVillageId")
     @Mapping(target = "loadingSite.siteId", source = "loadingSiteId")
     @Mapping(target = "dischargeSite.siteId", source = "dischargeSiteId")
     @Mapping(target = "placeOfDeliveryCountry.countryId", source = "placeOfDeliveryCountryId")
     @Mapping(target = "placeOfDeliveryProvince.provinceId", source = "placeOfDeliveryProvinceId")
     @Mapping(target = "placeOfDeliveryDistrict.districtId", source = "placeOfDeliveryDistrictId")
     @Mapping(target = "placeOfDeliveryCommune.communeId", source = "placeOfDeliveryCommuneId")
     @Mapping(target = "placeOfDeliveryVillage.villageId", source = "placeOfDeliveryVillageId")
     @Mapping(target = "uom.uomId", source = "uomId")
     @Mapping(target = "freightCurrency.currencyId", source = "freightCurrencyId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     @Mapping(target = "masterQuote.masterQuoteId", source = "masterQuoteId")
     @Mapping(target = "logisticService.logisticServiceId", source = "logisticServiceId")
     Shipment shipmentCreateDtoToShipment(ShipmentCreateDto createDto);

     @Mapping(target = "customer.customerId", source = "customerId")
     @Mapping(target = "shippingService.shippingServiceId", source = "shippingServiceId")
     @Mapping(target = "shippingTermStatus.shippingTermStatusId", source = "shippingTermStatusId")
     @Mapping(target = "incoterm.incotermId", source = "incotermId")
     @Mapping(target = "shipperCountry.countryId", source = "shipperCountryId")
     @Mapping(target = "shipperProvince.provinceId", source = "shipperProvinceId")
     @Mapping(target = "shipperDistrict.districtId", source = "shipperDistrictId")
     @Mapping(target = "shipperCommune.communeId", source = "shipperCommuneId")
     @Mapping(target = "shipperVillage.villageId", source = "shipperVillageId")
     @Mapping(target = "consigneeCountry.countryId", source = "consigneeCountryId")
     @Mapping(target = "consigneeProvince.provinceId", source = "consigneeProvinceId")
     @Mapping(target = "consigneeDistrict.districtId", source = "consigneeDistrictId")
     @Mapping(target = "consigneeCommune.communeId", source = "consigneeCommuneId")
     @Mapping(target = "consigneeVillage.villageId", source = "consigneeVillageId")
     @Mapping(target = "placeOfReceiptCountry.countryId", source = "placeOfReceiptCountryId")
     @Mapping(target = "placeOfReceiptProvince.provinceId", source = "placeOfReceiptProvinceId")
     @Mapping(target = "placeOfReceiptDistrict.districtId", source = "placeOfReceiptDistrictId")
     @Mapping(target = "placeOfReceiptCommune.communeId", source = "placeOfReceiptCommuneId")
     @Mapping(target = "placeOfReceiptVillage.villageId", source = "placeOfReceiptVillageId")
     @Mapping(target = "loadingSite.siteId", source = "loadingSiteId")
     @Mapping(target = "dischargeSite.siteId", source = "dischargeSiteId")
     @Mapping(target = "placeOfDeliveryCountry.countryId", source = "placeOfDeliveryCountryId")
     @Mapping(target = "placeOfDeliveryProvince.provinceId", source = "placeOfDeliveryProvinceId")
     @Mapping(target = "placeOfDeliveryDistrict.districtId", source = "placeOfDeliveryDistrictId")
     @Mapping(target = "placeOfDeliveryCommune.communeId", source = "placeOfDeliveryCommuneId")
     @Mapping(target = "placeOfDeliveryVillage.villageId", source = "placeOfDeliveryVillageId")
     @Mapping(target = "uom.uomId", source = "uomId")
     @Mapping(target = "freightCurrency.currencyId", source = "freightCurrencyId")
     @Mapping(target = "companyPaymentMethod.companyPaymentMethodId", source = "companyPaymentMethodId")
     Shipment shipmentUpdateDtoToShipment(ShipmentUpdateDto updateDto);

     @Mapping(target = "quote.quoteId", source = "quoteId")
     Shipment shipmentStatementAmountCreateDtoToShipment(ShipmentStatementAmountCreateDto createDto);

     Shipment issuedShipmentBillCreateDtoToShipment(IssuedShipmentBillCreateDto createDto);

     Shipment shipmentAuthorizationDtoToShipment(ShipmentAuthorizationDto authorizeDto);


}
