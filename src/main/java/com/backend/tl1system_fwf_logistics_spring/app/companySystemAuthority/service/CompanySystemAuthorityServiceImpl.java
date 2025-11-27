package com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.model.CompanySystemAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthority.repository.CompanySystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.service.CompanySystemAuthorityPlatformService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanySystemAuthorityServiceImpl implements CompanySystemAuthorityService {

    private final CompanySystemAuthorityDao companySystemAuthorityDao;
    private final CompanySystemAuthorityRepository companySystemAuthorityRepository;
    private final CompanySystemAuthorityPlatformService companySystemAuthorityPlatformService;


    @Override
    public List<Map<String, Object>> getCompanySystemAuthoritySelectionByCompanySystemRoleId(Headers headers, UUID authId, String sysCode, List<String> authorityCodes, String roleCode, Boolean onlyExtend, Boolean requiredMenu, String platformCode, Boolean isCheckedExist) {
        return companySystemAuthorityDao.getCompanySystemAuthorities(headers, authId, sysCode, authorityCodes, roleCode, onlyExtend, requiredMenu, platformCode, isCheckedExist);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanySystemAuthority companySystemAuthority) {

        // COMPANY SYSTEM AUTHORITY
        List<CompanySystemAuthorityPlatform> companySystemAuthorityPlatforms = new ArrayList<>(companySystemAuthority.getCompanySystemAuthorityPlatforms());

        companySystemAuthorityRepository.save(companySystemAuthority);

        // COMPANY SYSTEM AUTHORITY PLATFORM
        for (CompanySystemAuthorityPlatform companySystemAuthorityPlatform : companySystemAuthorityPlatforms) {
            companySystemAuthorityPlatform.setCompanySystemAuthority(companySystemAuthority);
        }
        companySystemAuthorityPlatformService.saveAll(headers, companySystemAuthorityPlatforms, companySystemAuthority.getDeletedCompanySystemAuthorityPlatformIds());

        return companySystemAuthority.getCompanySystemAuthorityId();
    }

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companySystemAuthorityDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companySystemAuthorities = companySystemAuthorityDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companySystemAuthorities.size()), companySystemAuthorities);
    }

    @Override
    public Map<String, Object> getDetailByCompanySystemAuthorityId(Headers headers, UUID companySystemAuthorityId) {
        return companySystemAuthorityDao.getDetailByCompanySystemAuthorityId(headers, companySystemAuthorityId);
    }

    @Override
    public Map<String, Object> getListExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();

        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

}
