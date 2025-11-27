
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyCustomerSystemAuthorityDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> export(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    Map<String, Object> getDetailByCompanyCustomerSystemAuthorityId(Headers headers,UUID companyCustomerSystemAuthorityId);
    List<Map<String, Object>> getSelectionByCompanyCustomerSystemRoleIdAndCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemRoleId, UUID companyCustomerSystemModuleId, Boolean isCheckedExist);
    List<Map<String, Object>> getSelectionByCompanyCustomerSystemModuleId(Headers headers, UUID companyCustomerSystemModuleId, Boolean isCheckedExist);

}

