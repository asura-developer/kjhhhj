package com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.service;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthLoginHistory.model.UserAuthLoginHistory;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface UserAuthLoginHistoryService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, UserAuthLoginHistory userAuthLoginHistory);

     Map<String, Object> getDetailByUserAuthLoginHistoryId(Headers headers, UUID userAuthLoginHistoryId);
}
