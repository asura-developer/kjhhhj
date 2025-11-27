package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.service;
import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model.SalesGroup;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SalesGroupService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, SalesGroup salesGroup);

     Map<String, Object> getDetailBySalesGroupId(Headers headers, UUID salesGroupId);
}
