package com.backend.tl1system_fwf_logistics_spring.app.companySystemModule.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanySystemModuleDao {

//    <<<<<< COMPANY_SYSTEM_MODULE_LIST >>>>>>
    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
    List<Map<String, Object>> listing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

//    <<<<<< COMPANY_SYSTEM_MODULE_DETAIL >>>>>>
    Map<String, Object> selectDetailByCompanySystemRoleId(Headers headers,UUID companySystemRoleId);

//    <<<<<< COMPANY_SYSTEM_MODULE_SELECTION >>>>>>
    List<Map<String, Object>> selectSelectionByCompanySystemRoleId(Headers headers, UUID companySystemRoleId, Boolean isCheckedExist);
}
