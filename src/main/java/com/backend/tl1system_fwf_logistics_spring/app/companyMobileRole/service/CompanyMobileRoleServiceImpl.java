
package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository.CompanyMobileRoleDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRole.repository.CompanyMobileRoleRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.CompanyMobileRoleSection;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.service.CompanyMobileRoleSectionService;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanyMobileRoleServiceImpl implements CompanyMobileRoleService {

    private final CompanyMobileRoleSectionService companyMobileRoleSectionService;
    private final CompanyMobileRoleDao companyMobileRoleDao;
    private final CompanyMobileRoleRepository companyMobileRoleRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyMobileRoleDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyMobileRole = companyMobileRoleDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyMobileRole.size()), companyMobileRole);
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

    @Override
    public Map<String, Object> getDetailByCompanyMobileRoleId(Headers headers, UUID companyMobileRoleId) {
        return companyMobileRoleDao.getDetailByCompanyMobileRoleId(headers, companyMobileRoleId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyMobileRole companyMobileRole) {

        List<CompanyMobileRoleSection> companyMobileRoleSections = new ArrayList<>(companyMobileRole.getCompanyMobileRoleSections());

        // SAVE COMPANY MOBILE ROLE
        companyMobileRoleRepository.save(companyMobileRole);

        // SET MOBILE ROLE TO SECTION
        for (CompanyMobileRoleSection companyMobileRoleSection : companyMobileRoleSections) {

            companyMobileRoleSection.setCompanyMobileRole(companyMobileRole);
        }

        companyMobileRoleSectionService.saveAll(headers, companyMobileRoleSections, companyMobileRole.getDeletedCompanyMobileRoleSectionIds());

        return companyMobileRole.getCompanyMobileRoleId();
    }
}

