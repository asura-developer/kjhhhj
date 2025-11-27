
package com.backend.tl1system_fwf_logistics_spring.app.subCompany.service;

import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompany;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.model.SubCompanyMapStruct;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository.SubCompanyDao;
import com.backend.tl1system_fwf_logistics_spring.app.subCompany.repository.SubCompanyRepository;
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
public class SubCompanyServiceImpl implements SubCompanyService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final SubCompanyDao subCompanyDao;
    private final SubCompanyRepository subCompanyRepository;
    private final SubCompanyMapStruct subCompanyMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? subCompanyDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> subCompany = subCompanyDao.listing(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : subCompany.size()), subCompany);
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
    public Map<String, Object> getDetailById(Headers headers, UUID subCompanyId) {
        return subCompanyDao.selectSubCompanyDetailBySubCompanyId(headers, subCompanyId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, SubCompany subCompany) {


        return null;

    }

}

