package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model;

import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ShipmentRouteMapStruct {

     ShipmentRoute shipmentRouteCreateDtoToShipmentRoute(ShipmentRouteCreateDto createDto);

     ShipmentRoute shipmentRouteUpdateDtoToShipmentRoute(ShipmentRouteUpdateDto updateDto);

     @Mapping(target = "shipment.shipmentId", source = "shipmentId")
     @Mapping(target = "agent.agentId", source = "agentId")
     @Mapping(target = "shippingMethod.shippingMethodId", source = "shippingMethodId")
     @Mapping(target = "originCountry.countryId", source = "originCountryId")
     @Mapping(target = "originProvince.provinceId", source = "originProvinceId")
     @Mapping(target = "originDistrict.districtId", source = "originDistrictId")
     @Mapping(target = "originCommune.communeId", source = "originCommuneId")
     @Mapping(target = "originVillage.villageId", source = "originVillageId")
     @Mapping(target = "destinationCountry.countryId", source = "destinationCountryId")
     @Mapping(target = "destinationProvince.provinceId", source = "destinationProvinceId")
     @Mapping(target = "destinationDistrict.districtId", source = "destinationDistrictId")
     @Mapping(target = "destinationCommune.communeId", source = "destinationCommuneId")
     @Mapping(target = "destinationVillage.villageId", source = "destinationVillageId")
     ShipmentRoute shipmentRouteSaveDtoToShipmentRoute(ShipmentRouteSaveDto saveDto);

}
