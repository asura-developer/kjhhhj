package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.service;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemCharge;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface QuoteItemChargeService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, QuoteItemCharge quoteItemCharge);

     void saveAll(Headers headers, List<QuoteItemCharge> quoteItemCharges, List<UUID> deletedQuoteItemChargeIds);

     Map<String, Object> getDetailByQuoteItemChargeId(Headers headers, UUID quoteItemChargeId);
}
