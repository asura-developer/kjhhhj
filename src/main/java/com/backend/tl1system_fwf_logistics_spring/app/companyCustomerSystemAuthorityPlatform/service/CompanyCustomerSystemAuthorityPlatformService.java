package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.service;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface CompanyCustomerSystemAuthorityPlatformService {

     Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);

     Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting, List<ColumnUtil> columnData);

     UUID save(Headers headers, CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform);
     void saveAll(Headers headers, List<CompanyCustomerSystemAuthorityPlatform> companyCustomerSystemAuthorityPlatforms, List<UUID> deletedCompanyCustomerSystemAuthorityPlatformIds);

     Map<String, Object> getDetailByCompanyCustomerSystemAuthorityPlatformId(Headers headers, UUID companyCustomerSystemAuthorityPlatformId);
}
