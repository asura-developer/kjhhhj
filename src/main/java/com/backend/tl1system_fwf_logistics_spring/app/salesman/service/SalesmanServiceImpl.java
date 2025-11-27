
package com.backend.tl1system_fwf_logistics_spring.app.salesman.service;

import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model.SalesTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanDao;
import com.backend.tl1system_fwf_logistics_spring.app.salesman.repository.SalesmanRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.service.SalesmanTeamService;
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
public class SalesmanServiceImpl implements SalesmanService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final SalesmanDao salesmanDao;
    private final SalesmanRepository salesmanRepository;
    private final SalesmanMapStruct salesmanMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final SalesmanTeamService salesmanTeamService;
    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? salesmanDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> salesman = salesmanDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : salesman.size()), salesman);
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
    public Map<String, Object> getDetailBySalesmanId(Headers headers, UUID salesmanId) {
        return salesmanDao.getDetailBySalesmanId(headers, salesmanId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Salesman salesman) {

        salesmanRepository.save(salesman);

        return salesman.getSalesmanId();
    }

}