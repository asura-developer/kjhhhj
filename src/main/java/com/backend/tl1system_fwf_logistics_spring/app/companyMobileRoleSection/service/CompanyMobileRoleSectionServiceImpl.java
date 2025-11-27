
package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.CompanyMobileRoleAuthority;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository.CompanyMobileRoleAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.service.CompanyMobileRoleAuthorityService;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository.CompanyMobileRoleSectionDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleSection.repository.CompanyMobileRoleSectionRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.extension.Extension;
import lombok.RequiredArgsConstructor;
import lombok.experimental.ExtensionMethod;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
@ExtensionMethod({Extension.class})
public class CompanyMobileRoleSectionServiceImpl implements CompanyMobileRoleSectionService {

    private final CompanyMobileRoleSectionDao companyMobileRoleSectionDao;
    private final CompanyMobileRoleSectionRepository companyMobileRoleSectionRepository;
    private final CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository;
    private final CompanyMobileRoleAuthorityService companyMobileRoleAuthorityService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyMobileRoleSectionDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyMobileRoleSection = companyMobileRoleSectionDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyMobileRoleSection.size()), companyMobileRoleSection);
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
    public Map<String, Object> getDetailByCompanyMobileRoleSectionId(Headers headers, UUID companyMobileRoleSectionId) {
        return companyMobileRoleSectionDao.getDetailByCompanyMobileRoleSectionId(headers, companyMobileRoleSectionId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyMobileRoleSection companyMobileRoleSection) {

        return null;
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CompanyMobileRoleSection> companyMobileRoleSections, List<UUID> deletedCompanyMobileRoleSectionIds) {

        // DELETE RECORD
        if (deletedCompanyMobileRoleSectionIds != null && !deletedCompanyMobileRoleSectionIds.isEmpty()) {

            companyMobileRoleSectionRepository.deleteByCompanyMobileRoleSectionIds(deletedCompanyMobileRoleSectionIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());

            companyMobileRoleAuthorityRepository.deleteByCompanyMobileRoleSectionIds(deletedCompanyMobileRoleSectionIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (companyMobileRoleSections != null && !companyMobileRoleSections.isEmpty()){

            for (CompanyMobileRoleSection companyMobileRoleSection : companyMobileRoleSections){

                CompanyMobileRoleSection data = null;

                if (companyMobileRoleSection.getCompanyMobileRoleSectionId() == null){

                    data = new CompanyMobileRoleSection();
                    data.setCompanyMobileRoleSectionCode(companyMobileRoleSection.getCompanyMobileRoleSectionCode().strAccept(36));
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());
                }
                else {

                    data = companyMobileRoleSectionRepository.findByCompanyMobileRoleSectionId(companyMobileRoleSection.getCompanyMobileRoleSectionId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());
                    }
                    else {

                        data = new CompanyMobileRoleSection();
                        data.setCompanyMobileRoleSectionCode(companyMobileRoleSection.getCompanyMobileRoleSectionCode().strAccept(36));
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());
                    }
                }

                data.setSectionTitle(companyMobileRoleSection.getSectionTitle());

                data.setSectionOrder(companyMobileRoleSection.getSectionOrder());

                data.setCompanyMobileRole(companyMobileRoleSection.getCompanyMobileRole());

                data.setActiveAt(companyMobileRoleSection.getActiveAt());
                data.setExpireAt(companyMobileRoleSection.getExpireAt());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);


                // SAVE COMPANY MOBILE ROLE SECTION DATA
                companyMobileRoleSectionRepository.save(data);

                // PASS COMPANY MOBILE ROLE AUTHORITY DATA
                if (companyMobileRoleSection.getCompanyMobileRoleAuthorities() != null && !companyMobileRoleSection.getCompanyMobileRoleAuthorities().isEmpty()) {

                    for (CompanyMobileRoleAuthority companyMobileRoleAuthority : companyMobileRoleSection.getCompanyMobileRoleAuthorities()) {

                        companyMobileRoleAuthority.setCompanySystemAuthority(companyMobileRoleAuthority.getCompanySystemAuthority());
                        companyMobileRoleAuthority.setCompanyMobileRoleSection(data);
                    }
                }

                List<CompanyMobileRoleAuthority> companyMobileRoleAuthorities = companyMobileRoleSection.getCompanyMobileRoleAuthorities() != null ? new ArrayList<>(companyMobileRoleSection.getCompanyMobileRoleAuthorities()) : new ArrayList<>();

                // SAVE COMPANY MOBILE ROLE AUTHORITY LIST
                companyMobileRoleAuthorityService.saveAll(headers, companyMobileRoleAuthorities, companyMobileRoleSection.getDeletedCompanyMobileRoleAuthorityIds());
            }
        }
    }
}

