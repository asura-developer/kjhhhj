
package com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.service;

import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.repository.QuoteCommodityDao;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.repository.QuoteCommodityRepository;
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
public class QuoteCommodityServiceImpl implements QuoteCommodityService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final QuoteCommodityDao quoteCommodityDao;
    private final QuoteCommodityRepository quoteCommodityRepository;
    private final QuoteCommodityMapStruct quoteCommodityMapStruct;
    private final JdbcTemplate jdbcTemplate;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? quoteCommodityDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> quoteCommodity = quoteCommodityDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : quoteCommodity.size()), quoteCommodity);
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
    public Map<String, Object> getDetailByQuoteCommodityId(Headers headers, UUID quoteCommodityId) {
        return quoteCommodityDao.getDetailByQuoteCommodityId(headers, quoteCommodityId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, QuoteCommodity quoteCommodity) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<QuoteCommodity> quoteCommodities, List<UUID> deletedQuoteCommodityIds) {

        // Delete Quote Commodities
        if (deletedQuoteCommodityIds != null && !deletedQuoteCommodityIds.isEmpty()) {
            quoteCommodityRepository.deleteByQuoteCommodityId(deletedQuoteCommodityIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if(!quoteCommodities.isEmpty()) {

            for (QuoteCommodity quoteCommodity : quoteCommodities) {

                QuoteCommodity data = null;

                if (quoteCommodity.getQuoteCommodityId() == null) {
                    data = new QuoteCommodity();

                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);
                } else {
                    data = quoteCommodityRepository.findByQuoteCommodityId(quoteCommodity.getQuoteCommodityId());

                    if(data != null) {
                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());
                    } else {
                        data = new QuoteCommodity();

                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                data.setQuote(quoteCommodity.getQuote());
                data.setCommodity(quoteCommodity.getCommodity());

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                quoteCommodityRepository.save(data);

            }

        }
    }

}

