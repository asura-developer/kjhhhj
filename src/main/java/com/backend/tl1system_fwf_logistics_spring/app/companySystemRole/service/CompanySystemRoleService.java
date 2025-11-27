package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanySystemRoleService {
    Map<String, Object> getCompanySystemRoleList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    UUID save(Headers headers, CompanySystemRole companySystemRole);
    Map<String, Object> getDetailByCompanySystemRoleId(Headers headers, UUID CompanySystemRoleId);
}
