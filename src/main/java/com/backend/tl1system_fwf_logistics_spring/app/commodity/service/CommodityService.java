package com.backend.tl1system_fwf_logistics_spring.app.commodity.service;
import com.backend.tl1system_fwf_logistics_spring.app.commodity.model.Commodity;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CommodityService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, Commodity commodity);

     Map<String, Object> getDetailByCommodityId(Headers headers, UUID commodityId);
}
