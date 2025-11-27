package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model;

import java.util.UUID;

public record ShipmentContainerDetailSaveDto(
        UUID shipmentContainerDetailId,
        UUID commodityId,
        String commodityRemark,
        String hsCode,
        Integer packageAmount,
        Integer pieceAmount,
        Double dimensionLength,
        Double dimensionWidth,
        Double dimensionHeight,
        Double weightValue,
        Double cbmValue

) {}
