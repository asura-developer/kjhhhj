package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.service;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainerDetail.model.ShipmentContainerDetail;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentContainerDetailService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ShipmentContainerDetail shipmentItem);
     void saveAll(Headers headers, List<ShipmentContainerDetail> shipmentItems, List<UUID> deletedShipmentContainerDetailIds);

     Map<String, Object> getDetailByShipmentContainerDetailId(Headers headers, UUID shipmentContainerDetailId);
}
