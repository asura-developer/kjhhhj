package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.service;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyMobileRoleAuthorityService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CompanyMobileRoleAuthority companyMobileRoleAuthority);

     void saveAll(Headers headers, List<CompanyMobileRoleAuthority> companyMobileRoleAuthorities, List<UUID> deletedCompanyMobileRoleAuthorityIds);

     Map<String, Object> getDetailByCompanyMobileRoleAuthorityId(Headers headers, UUID companyMobileRoleAuthorityId);
}
