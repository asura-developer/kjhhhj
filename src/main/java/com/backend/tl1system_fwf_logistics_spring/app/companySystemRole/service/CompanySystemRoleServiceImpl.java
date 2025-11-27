package com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.model.CompanySystemRole;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository.CompanySystemRoleDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRole.repository.CompanySystemRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.model.CompanySystemRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemRoleAuthority.service.CompanySystemRoleAuthorityService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanySystemRoleServiceImpl implements CompanySystemRoleService {

    private final CompanySystemRoleDao companySystemRoleDao;
    private final CompanySystemRoleRepository companySystemRoleRepository;
    private final CompanySystemRoleAuthorityService companySystemRoleAuthorityService;

    @Override
    public Map<String, Object> getCompanySystemRoleList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");
        int total = pageSize > 0 ? companySystemRoleDao.countListing(headers, filter, fields, sorting) : 0;

        List<Map<String, Object>> companySystemRoles = companySystemRoleDao.getList(headers, filter, fields, sorting);

        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companySystemRoles.size()), companySystemRoles);
    }

    @Override
    public Map<String, Object> getDetailByCompanySystemRoleId(Headers headers, UUID companySystemRoleId) {

        return companySystemRoleDao.getDetailByCompanySystemRoleId(headers, companySystemRoleId, true);

    }

    @Transactional
    @Override
    public UUID save(Headers headers, CompanySystemRole companySystemRole) {

        // COMPANY SYSTEM ROLE
        List<CompanySystemRoleAuthority> companySystemRoleAuthorities = new ArrayList<>(companySystemRole.getCompanySystemRoleAuthorities());

        companySystemRoleRepository.save(companySystemRole);

        // COMPANY SYSTEM ROLE AUTHORITY
        for (CompanySystemRoleAuthority companySystemRoleAuthority : companySystemRoleAuthorities) {
            companySystemRoleAuthority.setCompanySystemRole(companySystemRole);
        }
        companySystemRoleAuthorityService.saveAll(headers, companySystemRoleAuthorities, companySystemRole.getDeletedCompanySystemRoleAuthorityIds());

        return companySystemRole.getCompanySystemRoleId();
    }
}