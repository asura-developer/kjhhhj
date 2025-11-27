
package com.backend.tl1system_fwf_logistics_spring.app.salesGroup.service;

import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.repository.SalesGroupDao;
import com.backend.tl1system_fwf_logistics_spring.app.salesGroup.repository.SalesGroupRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class SalesGroupServiceImpl implements SalesGroupService {

    private final SalesGroupDao salesGroupDao;
    private final SalesGroupRepository salesGroupRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? salesGroupDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> salesGroup = salesGroupDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : salesGroup.size()), salesGroup);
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
    public Map<String, Object> getDetailBySalesGroupId(Headers headers, UUID salesGroupId) {
        return salesGroupDao.getDetailBySalesGroupId(headers, salesGroupId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, SalesGroup salesGroup) {

        salesGroupRepository.save(salesGroup);

        return salesGroup.getSalesGroupId();

    }

}

