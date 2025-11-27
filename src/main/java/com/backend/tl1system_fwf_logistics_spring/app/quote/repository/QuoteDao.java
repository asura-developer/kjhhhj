
package com.backend.tl1system_fwf_logistics_spring.app.quote.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface QuoteDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> getDetailByMasterQuoteId(Headers headers, UUID masterQuoteId);

    Map<String, Object> getStatementAmountByShipment(Headers headers, Map<String, Object> filter);
    List<Map<String, Object>> getShipmentQuoteAvailableList(Headers headers, UUID shipmentId);

    List<Map<String, Object>> getQuoteBill(Headers headers, List<UUID> quoteIds);
    List<Map<String, Object>> getIssuedHistoryList(Headers headers, Map<String, Object> filter);

}

