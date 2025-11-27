package com.backend.tl1system_fwf_logistics_spring.app.branch.service;

import com.backend.tl1system_fwf_logistics_spring.app.branch.model.*;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface BranchService {

    UUID save(Headers headers, Branch branch);
    Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);
    Map<String, Object> getDetailByBranchId(Headers headers, UUID branchId);
    Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

}
