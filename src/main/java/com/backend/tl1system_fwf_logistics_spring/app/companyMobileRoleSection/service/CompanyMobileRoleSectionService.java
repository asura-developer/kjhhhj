package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.service;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSection;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyMobileRoleSectionService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CompanyMobileRoleSection companyMobileRoleSection);

     void saveAll(Headers headers, List<CompanyMobileRoleSection> companyMobileRoleSections, List<UUID> deletedCompanyMobileRoleSectionIds);

     Map<String, Object> getDetailByCompanyMobileRoleSectionId(Headers headers, UUID companyMobileRoleSectionId);
}
