
package com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository.CompanyCustomerSystemAuthorityDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthority.repository.CompanyCustomerSystemAuthorityRepository;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.model.CompanyCustomerSystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.app.companyCustomerSystemAuthorityPlatform.service.CompanyCustomerSystemAuthorityPlatformService;
import com.backend.tl1system_fwf_logistics_spring.app.companySystemAuthorityPlatform.model.CompanySystemAuthorityPlatform;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CompanyCustomerSystemAuthorityServiceImpl implements CompanyCustomerSystemAuthorityService {

    private final CompanyCustomerSystemAuthorityDao companyCustomerSystemAuthorityDao;
    private final CompanyCustomerSystemAuthorityRepository companyCustomerSystemAuthorityRepository;
    private final CompanyCustomerSystemAuthorityPlatformService companyCustomerSystemAuthorityPlatformService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyCustomerSystemAuthorityDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyCustomerSystemAuthority = companyCustomerSystemAuthorityDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyCustomerSystemAuthority.size()), companyCustomerSystemAuthority);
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
    public Map<String, Object> getDetailByCompanyCustomerSystemAuthorityId(Headers headers, UUID companyCustomerSystemAuthorityId) {
        return companyCustomerSystemAuthorityDao.getDetailByCompanyCustomerSystemAuthorityId(headers, companyCustomerSystemAuthorityId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyCustomerSystemAuthority companyCustomerSystemAuthority) {

        // COMPANY SYSTEM AUTHORITY
        List<CompanyCustomerSystemAuthorityPlatform> companyCustomerSystemAuthorityPlatforms = new ArrayList<>(companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityPlatforms());

        companyCustomerSystemAuthorityRepository.save(companyCustomerSystemAuthority);

        // COMPANY SYSTEM AUTHORITY PLATFORM
        for (CompanyCustomerSystemAuthorityPlatform companyCustomerSystemAuthorityPlatform : companyCustomerSystemAuthorityPlatforms) {
            companyCustomerSystemAuthorityPlatform.setCompanyCustomerSystemAuthority(companyCustomerSystemAuthority);
        }
        companyCustomerSystemAuthorityPlatformService.saveAll(headers, companyCustomerSystemAuthorityPlatforms, companyCustomerSystemAuthority.getDeletedCompanyCustomerSystemAuthorityPlatformIds());

        return companyCustomerSystemAuthority.getCompanyCustomerSystemAuthorityId();

    }

}

