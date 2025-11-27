package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.service;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodity;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface QuoteCommodityService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, QuoteCommodity quoteCommodity);

     void saveAll(Headers headers, List<QuoteCommodity> quoteCommodities, List<UUID> deletedQuoteCommodityIds);

     Map<String, Object> getDetailByQuoteCommodityId(Headers headers, UUID quoteCommodityId);
}
