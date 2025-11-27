package com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.service;
import com.backend.tl1system_fwf_logistics_spring.app.gmtTimezone.model.GmtTimezone;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface GmtTimezoneService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, GmtTimezone gmtTimezone);

     Map<String, Object> getDetailByGmtTimezoneId(Headers headers, UUID gmtTimezoneId);
}
