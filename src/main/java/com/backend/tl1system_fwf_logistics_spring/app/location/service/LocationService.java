package com.backend.tl1system_fwf_logistics_spring.app.location.service;
import com.backend.tl1system_fwf_logistics_spring.app.location.model.Location;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LocationService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, Location location);

     Map<String, Object> getDetailByLocationId(Headers headers, UUID locationId);
}
