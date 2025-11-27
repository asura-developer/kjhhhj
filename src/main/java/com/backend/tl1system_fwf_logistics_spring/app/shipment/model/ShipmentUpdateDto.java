package com.backend.tl1system_fwf_logistics_spring.app.shipment.model;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainerSaveDto;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRouteSaveDto;
import jakarta.validation.constraints.NotNull;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.*;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentUpdateDto(
        @NotNull UUID shipmentId,
        String mblNumber,
        String hblNumber,
        String jobNumber,
        String blCode,
        String invoicePackingNumber,

        UUID customerId,

        UUID shippingServiceId,
        UUID shippingTermStatusId,
        UUID incotermId,

        String shipper,
        UUID shipperCountryId,
        UUID shipperProvinceId,
        UUID shipperDistrictId,
        UUID shipperCommuneId,
        UUID shipperVillageId,

        String consignee,
        UUID consigneeCountryId,
        UUID consigneeProvinceId,
        UUID consigneeDistrictId,
        UUID consigneeCommuneId,
        UUID consigneeVillageId,

        String notifyParty,

        UUID placeOfReceiptCountryId,
        UUID placeOfReceiptProvinceId,
        UUID placeOfReceiptDistrictId,
        UUID placeOfReceiptCommuneId,
        UUID placeOfReceiptVillageId,

        UUID loadingSiteId,
        UUID dischargeSiteId,

        UUID placeOfDeliveryCountryId,
        UUID placeOfDeliveryProvinceId,
        UUID placeOfDeliveryDistrictId,
        UUID placeOfDeliveryCommuneId,
        UUID placeOfDeliveryVillageId,

        String preCarriageBy,

        UUID uomId,

        UUID freightCurrencyId,
        UUID companyPaymentMethodId,
        Integer issuedBillStatus,

        String shippingMark,
        String shipmentRemark,
        String description,

        List<ShipmentContainerSaveDto> shipmentContainers,
        List<UUID> deletedShipmentContainerIds,

        List<ShipmentRouteSaveDto> shipmentRoutes,
        List<UUID> deletedShipmentRouteIds
) {}
