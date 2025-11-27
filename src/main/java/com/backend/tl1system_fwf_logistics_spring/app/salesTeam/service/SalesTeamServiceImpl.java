
package com.backend.tl1system_fwf_logistics_spring.app.salesTeam.service;

import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.repository.SalesTeamDao;
import com.backend.tl1system_fwf_logistics_spring.app.salesTeam.repository.SalesTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.SalesmanTeam;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.service.SalesmanTeamService;
import com.backend.tl1system_fwf_logistics_spring.app.userAuthSystemRole.model.UserAuthSystemRole;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SalesTeamServiceImpl implements SalesTeamService {

    private final SalesTeamDao salesTeamDao;
    private final SalesTeamRepository salesTeamRepository;
    private final SalesmanTeamService salesmanTeamService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? salesTeamDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> salesTeam = salesTeamDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : salesTeam.size()), salesTeam);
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
    public Map<String, Object> getDetailBySalesTeamId(Headers headers, UUID salesTeamId) {
        return salesTeamDao.getDetailBySalesTeamId(headers, salesTeamId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, SalesTeam salesTeam) {

        List<SalesmanTeam> salesmanTeams = new ArrayList<>(salesTeam.getSalesmanTeams());

        salesTeamRepository.save(salesTeam);

        for (SalesmanTeam salesmanTeam : salesmanTeams){
            salesmanTeam.setSalesTeam(salesTeam);
        }

        salesmanTeamService.saveAll(headers, salesmanTeams, salesTeam.getDeletedSalesmanTeamIds());


        return salesTeam.getSalesTeamId();

    }

}

