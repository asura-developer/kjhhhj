package com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.service;

import com.backend.tl1system_fwf_logistics_spring.app.shippingServiceMethod.model.ShippingServiceMethod;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface ShippingServiceMethodService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, ShippingServiceMethod shippingServiceMethod);

     Map<String, Object> getDetailByShippingServiceMethodId(Headers headers, UUID shippingServiceMethodId);
}
