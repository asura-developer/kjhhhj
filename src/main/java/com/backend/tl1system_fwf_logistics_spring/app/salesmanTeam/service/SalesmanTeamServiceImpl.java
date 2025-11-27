
package com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.service;

import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamDao;
import com.backend.tl1system_fwf_logistics_spring.app.salesmanTeam.repository.SalesmanTeamRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AppUtil;
import com.backend.tl1system_fwf_logistics_spring.util.AuthUtil;
import com.backend.tl1system_fwf_logistics_spring.util.MsgLocaleUtil;
import com.backend.tl1system_fwf_logistics_spring.util.SqlUtil;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Slf4j
@Service
@RequiredArgsConstructor
public class SalesmanTeamServiceImpl implements SalesmanTeamService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final SalesmanTeamDao salesmanTeamDao;
    private final SalesmanTeamRepository salesmanTeamRepository;
    private final SalesmanTeamMapStruct salesmanTeamMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? salesmanTeamDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> salesmanTeam = salesmanTeamDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : salesmanTeam.size()), salesmanTeam);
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
    public Map<String, Object> getDetailBySalesmanTeamId(Headers headers, UUID salesmanTeamId) {
        return salesmanTeamDao.getDetailBySalesmanTeamId(headers, salesmanTeamId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, SalesmanTeam salesmanTeam) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<SalesmanTeam> salesmanTeams, List<UUID> deletedSalesmanTeamIds) {

//        if (!deletedSalesmanTeamIds.isEmpty()) {
//            salesmanTeamRepository.deleteBySalesmanTeamIds(deletedSalesmanTeamIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
//        }

        if (!salesmanTeams.isEmpty()){

            for (SalesmanTeam salesmanTeam : salesmanTeams){

                SalesmanTeam data = null;

                if (salesmanTeam.getSalesmanTeamId() == null) {

                    data = new SalesmanTeam();
                    data.setSalesTeam(salesmanTeam.getSalesTeam());
                    data.setSalesman(salesmanTeam.getSalesman());
                    data.setSalesReferenceId(salesmanTeam.getSalesReferenceId());

                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                    data.setOperationStatus(1);
                    data.setVisibleStatus(1);
                    data.setDeletedStatus(0);
                }
                else {

                    data = salesmanTeamRepository.findBySalesmanTeamId(salesmanTeam.getSalesmanTeamId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    } else {

                        data = new SalesmanTeam();
                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);

                        data.setOperationStatus(1);
                        data.setVisibleStatus(1);
                        data.setDeletedStatus(0);
                    }

                }

                data.setEnableStatus(salesmanTeam.getEnableStatus() != null ? salesmanTeam.getEnableStatus() : 0);

                salesmanTeamRepository.save(data);

            }

        }
    }
}

