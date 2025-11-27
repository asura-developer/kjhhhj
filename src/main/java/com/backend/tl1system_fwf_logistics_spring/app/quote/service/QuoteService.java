package com.backend.tl1system_fwf_logistics_spring.app.quote.service;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.Quote;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface QuoteService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, Quote quote);

     Map<String, Object> getDetailByMasterQuoteId(Headers headers, UUID masterQuoteId);
     Map<String, Object> getStatementAmountByShipment(Headers headers, Map<String, Object> filter);
     List<Map<String, Object>> getShipmentQuoteAvailableList(Headers headers, UUID shipmentId);

     List<Map<String, Object>> getQuoteBill(Headers headers, List<UUID> quoteIds);
     List<Map<String, Object>> getIssuedHistoryList(Headers headers, Map<String, Object> filter);
}
