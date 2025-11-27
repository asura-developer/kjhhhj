package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanySystemAuthorityDao {
    List<Map<String, Object>> getCompanySystemAuthorities(Headers headers, UUID authId, String sysCode, List<String> authorityCodes, String roleCode, Boolean onlyExtend, Boolean requiredMenu, String platformCode, Boolean isCheckedExist);
    List<Map<String, Object>> getSelectionByCompanySystemRoleIdAndCompanySystemModuleId(Headers headers, UUID companySystemRoleId, UUID companySystemModuleId, Boolean isCheckedExist);
    List<Map<String, Object>> getSelectionByCompanySystemModuleId(Headers headers, UUID companySystemModuleId, Boolean isCheckedExist);
    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    Map<String, Object> getDetailByCompanySystemAuthorityId(Headers headers, UUID companySystemAuthorityId);
    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
}
