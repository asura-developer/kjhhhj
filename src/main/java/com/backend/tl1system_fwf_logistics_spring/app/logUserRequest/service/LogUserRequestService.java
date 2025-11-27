package com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.service;
import com.backend.tl1system_fwf_logistics_spring.app.logUserRequest.model.LogUserRequest;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface LogUserRequestService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     String save(Headers headers, LogUserRequest logUserRequest);

     Map<String, Object> getDetailByLogUserRequestId(Headers headers, UUID logUserRequestId);
}
