package com.backend.tl1system_fwf_logistics_spring.app.salesmanType.service;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanType.model.SalesmanType;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SalesmanTypeService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, SalesmanType salesmanType);

     Map<String, Object> getDetailBySalesmanTypeId(Headers headers, UUID salesmanTypeId);
}
