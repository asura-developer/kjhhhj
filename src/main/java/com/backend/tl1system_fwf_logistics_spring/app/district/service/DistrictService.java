package com.backend.tl1system_fwf_logistics_spring.app.district.service;
import com.backend.tl1system_fwf_logistics_spring.app.district.model.District;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface DistrictService {

     Map<String, Object> getListing(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, District district);

     Map<String, Object> getDetailById(Headers headers, UUID districtId);
}
