package com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.service;
import com.backend.tl1system_fwf_logistics_spring.app.systemCustomerType.model.SystemCustomerType;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface SystemCustomerTypeService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, SystemCustomerType systemCustomerType);

     Map<String, Object> getDetailBySystemCustomerTypeId(Headers headers, UUID systemCustomerTypeId);
}
