
package com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.service;

import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchType;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.model.CompanyBranchTypeMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.repository.CompanyBranchTypeDao;
import com.backend.tl1system_fwf_logistics_spring.app.companyBranchType.repository.CompanyBranchTypeRepository;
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
public class CompanyBranchTypeServiceImpl implements CompanyBranchTypeService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final CompanyBranchTypeDao companyBranchTypeDao;
    private final CompanyBranchTypeRepository companyBranchTypeRepository;
    private final CompanyBranchTypeMapStruct companyBranchTypeMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? companyBranchTypeDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> companyBranchType = companyBranchTypeDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : companyBranchType.size()), companyBranchType);
    }

    @Override
    public Map<String, Object> getListingExport(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting, List<ColumnUtil> columnData){

        // Match Data & Columns
        List<Map<String, Object>> rowData = new ArrayList<>();


        Map<String, Object> exportData = new LinkedHashMap<>();
        exportData.put("columnData", columnData);
        exportData.put("rowData", rowData);

        return exportData;
    }

    @Override
    public Map<String, Object> getDetailById(Headers headers, UUID companyBranchTypeId) {
        return companyBranchTypeDao.getDetailByCompanyBranchTypeId(headers, companyBranchTypeId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, CompanyBranchType companyBranchType) {


        return null;

    }

}

