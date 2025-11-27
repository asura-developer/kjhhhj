package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanySystemRoleDao {

    Map<String, Object> getSelectionListByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist);
    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    Map<String, Object> getDetailByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist);
}
