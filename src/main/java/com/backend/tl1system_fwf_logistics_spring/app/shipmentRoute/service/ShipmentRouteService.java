package com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.service;
import com.backend.tl1system_fwf_logistics_spring.app.shipmentRoute.model.ShipmentRoute;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShipmentRouteService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ShipmentRoute shipmentRoute);

     void saveAll(Headers headers, List<ShipmentRoute> shipmentRoutes, List<UUID> deletedShipmentRouteIds);

     Map<String, Object> getDetailByShipmentRouteId(Headers headers, UUID shipmentRouteId);
}
