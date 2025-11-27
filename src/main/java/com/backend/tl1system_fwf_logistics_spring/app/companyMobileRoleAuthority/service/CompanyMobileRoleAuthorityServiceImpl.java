
package com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository.CompanyMobileRoleAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyMobileRoleAuthority.repository.CompanyMobileRoleAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanyMobileRoleAuthorityServiceImpl implements CompanyMobileRoleAuthorityService {

    private final CompanyMobileRoleAuthorityDao companyMobileRoleAuthorityDao;
    private final CompanyMobileRoleAuthorityRepository companyMobileRoleAuthorityRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyMobileRoleAuthorityDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyMobileRoleAuthority = companyMobileRoleAuthorityDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyMobileRoleAuthority.size()), companyMobileRoleAuthority);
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
    public Map<String, Object> getDetailByCompanyMobileRoleAuthorityId(Headers headers, UUID companyMobileRoleAuthorityId) {
        return companyMobileRoleAuthorityDao.getDetailByCompanyMobileRoleAuthorityId(headers, companyMobileRoleAuthorityId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyMobileRoleAuthority companyMobileRoleAuthority) {

        return null;
    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<CompanyMobileRoleAuthority> companyMobileRoleAuthorities, List<UUID> deletedCompanyMobileRoleAuthorityIds) {

        // DELETE RECORD COMPANY MOBILE ROLE AUTHORITY BY IDS
        if (deletedCompanyMobileRoleAuthorityIds != null && !deletedCompanyMobileRoleAuthorityIds.isEmpty()) {

            companyMobileRoleAuthorityRepository.deleteByCompanyMobileRoleAuthorityIds(deletedCompanyMobileRoleAuthorityIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        List<CompanyMobileRoleAuthority> companyMobileRoleAuthorityList = new ArrayList<>();

        if (companyMobileRoleAuthorities != null && !companyMobileRoleAuthorities.isEmpty()) {

            for (CompanyMobileRoleAuthority companyMobileRoleAuthority : companyMobileRoleAuthorities) {

                CompanyMobileRoleAuthority data = null;

                if (companyMobileRoleAuthority.getCompanyMobileRoleAuthorityId() == null) {

                    data = new CompanyMobileRoleAuthority();
                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                } else {

                    data = companyMobileRoleAuthorityRepository.findByCompanyMobileRoleAuthorityId(companyMobileRoleAuthority.getCompanyMobileRoleAuthorityId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());
                    } else {

                        data = new CompanyMobileRoleAuthority();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());
                    }
                }


                data.setCompanyMobileRoleSection(companyMobileRoleAuthority.getCompanyMobileRoleSection());
                data.setCompanySystemAuthority(companyMobileRoleAuthority.getCompanySystemAuthority());

                data.setMainAuthorityStatus(companyMobileRoleAuthority.getMainAuthorityStatus());
                data.setAuthorityOrder(companyMobileRoleAuthority.getAuthorityOrder());

                data.setActiveAt(companyMobileRoleAuthority.getActiveAt());
                data.setExpireAt(companyMobileRoleAuthority.getExpireAt());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                companyMobileRoleAuthorityList.add(data);
            }

            companyMobileRoleAuthorityRepository.saveAll(companyMobileRoleAuthorityList);
        }
    }
}

