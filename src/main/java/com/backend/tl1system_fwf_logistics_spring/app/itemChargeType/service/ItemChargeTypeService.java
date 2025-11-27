package com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.service;
import com.backend.tl1system_fwf_logistics_spring.app.itemChargeType.model.ItemChargeType;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ItemChargeTypeService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ItemChargeType itemChargeType);

     Map<String, Object> getDetailByItemChargeTypeId(Headers headers, UUID itemChargeTypeId);
}
