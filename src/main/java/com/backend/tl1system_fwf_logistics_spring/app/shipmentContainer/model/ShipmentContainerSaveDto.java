package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model;

import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetailSaveDto;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import java.util.List;
import java.util.UUID;

@JsonIgnoreProperties(ignoreUnknown = true)
public record ShipmentContainerSaveDto(
        UUID shipmentContainerId,
        String containerNumber,
        UUID containerSizeId,
        String containerSealNumber,
        List<ShipmentContainerDetailSaveDto> shipmentItems,
        List<UUID> deletedShipmentContainerDetailIds
) {}
