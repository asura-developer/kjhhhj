package com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.service;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentContainer.model.ShipmentContainer;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentContainerService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ShipmentContainer shipmentContainer);
     void saveAll(Headers headers, List<ShipmentContainer> shipmentContainers, List<UUID> deletedShipmentContainerIds);

     Map<String, Object> getDetailByShipmentContainerId(Headers headers, UUID shipmentContainerId);
}
