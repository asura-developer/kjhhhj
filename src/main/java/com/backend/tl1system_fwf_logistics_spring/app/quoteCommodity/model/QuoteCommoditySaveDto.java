package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model;

import java.util.UUID;

public record QuoteCommoditySaveDto(
        UUID quoteCommodityId,
        UUID quoteId,
        UUID commodityId
) {
}
