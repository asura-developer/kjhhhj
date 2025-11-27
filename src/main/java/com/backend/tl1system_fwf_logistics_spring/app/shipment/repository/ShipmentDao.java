
package com.backend.tl1system_fwf_logistics_spring.app.shipment.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter);

    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId);

    List<Map<String, Object>> getShipmentStatementAmountList(Headers headers, Map<String, Object> filter);

}

