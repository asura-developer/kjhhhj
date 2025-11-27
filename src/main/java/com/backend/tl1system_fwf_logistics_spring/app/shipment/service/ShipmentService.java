package com.backend.tl1system_fwf_logistics_spring.app.shipment.service;
import com.backend.tl1system_fwf_logistics_spring.app.shipment.model.Shipment;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);
     List<Map<String, Object>> getCustomerBillList(Headers headers, Map<String, Object> filter);

     UUID save(Headers headers, Shipment shipment);
     UUID issuedBill(Headers headers, Shipment shipment);
     UUID shipmentAuthorization(Headers headers, Shipment shipment);

     UUID saveShipmentStatementAmount(Headers headers, Shipment shipment);

     Map<String, Object> getDetailByShipmentId(Headers headers, UUID shipmentId);

     List<Map<String, Object>> getShipmentStatementAmountList(Headers headers, Map<String, Object> filter);
}
