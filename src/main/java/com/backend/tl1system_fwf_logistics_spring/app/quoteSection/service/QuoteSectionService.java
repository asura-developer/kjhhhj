package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.service;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface QuoteSectionService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, QuoteSection quoteSection);
     void saveAll(Headers headers, List<QuoteSection> quoteSections, List<UUID> deletedQuoteSectionIds);

     Map<String, Object> getDetailByQuoteSectionId(Headers headers, UUID quoteSectionId);
}
