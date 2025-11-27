package com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.UUID;

public interface CompanySystemRoleAuthorityService {
    void saveAll(Headers headers, List<CompanySystemRoleAuthority> companySystemRoleAuthorities, List<UUID> deletedCompanySystemRoleAuthorityIds);
}
