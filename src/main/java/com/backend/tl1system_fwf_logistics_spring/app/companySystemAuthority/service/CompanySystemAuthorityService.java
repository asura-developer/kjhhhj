package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanySystemAuthorityService {
    List<Map<String, Object>> getCompanySystemAuthoritySelectionByCompanySystemRoleId(Headers headers, UUID authId, String sysCode, List<String> authorityCodes, String roleCode, Boolean onlyExtend, Boolean requiredMenu, String platformCode, Boolean isCheckedExist);
    UUID save(Headers headers, CompanySystemAuthority companySystemAuthority);
    Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);
    Map<String, Object> getDetailByCompanySystemAuthorityId(Headers headers, UUID companySystemAuthorityId);

    Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);
}
