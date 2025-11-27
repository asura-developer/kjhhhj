package com.backend.tl1system_fwf_logistics_spring.app.masterQuote.service;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface MasterQuoteService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, MasterQuote masterQuote);

     UUID updateToAwarded(Headers headers, MasterQuote masterQuote);
     UUID delete(Headers headers, MasterQuote masterQuote);

     Map<String, Object> getDetailByMasterQuoteId(Headers headers, UUID masterQuoteId);
}
