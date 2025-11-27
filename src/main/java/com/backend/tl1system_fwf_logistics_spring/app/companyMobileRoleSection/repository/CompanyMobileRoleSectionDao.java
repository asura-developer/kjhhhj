
package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyMobileRoleSectionDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> getDetailByCompanyMobileRoleSectionId(Headers headers,UUID companyMobileRoleSectionId);

    List<Map<String, Object>> getSelectionListByCompanyMobileRoleId(Headers headers, UUID companyMobileRoleId);

}

