
package com.backend.tl1system_fwf_logistics_spring.app.quoteSection.service;

import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.service.QuoteItemChargeService;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.repository.QuoteSectionDao;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.repository.QuoteSectionRepository;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;
import com.backend.tl1system_fwf_logistics_spring.base.Paginate;
import com.backend.tl1system_fwf_logistics_spring.exportUtil.ColumnUtil;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class QuoteSectionServiceImpl implements QuoteSectionService {

    private final QuoteSectionDao quoteSectionDao;
    private final QuoteSectionRepository quoteSectionRepository;
    private final QuoteItemChargeService quoteItemChargeService;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? quoteSectionDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> quoteSection = quoteSectionDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : quoteSection.size()), quoteSection);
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
    public Map<String, Object> getDetailByQuoteSectionId(Headers headers, UUID quoteSectionId) {
        return quoteSectionDao.getDetailByQuoteSectionId(headers, quoteSectionId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, QuoteSection quoteSection) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<QuoteSection> quoteSections, List<UUID> deletedQuoteSectionIds) {

        // DELETE RECORD
        if (deletedQuoteSectionIds != null && !deletedQuoteSectionIds.isEmpty()) {
            quoteSectionRepository.deleteByQuoteSectionIds(deletedQuoteSectionIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if (quoteSections != null && !quoteSections.isEmpty()){

            for (QuoteSection quoteSection : quoteSections){

                QuoteSection data;

                if (quoteSection.getQuoteSectionId() == null){

                    data = new QuoteSection();

                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());
                }
                else {

                    data = quoteSectionRepository.findByQuoteSectionId(quoteSection.getQuoteSectionId());

                    if (data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());
                    }
                    else {

                        data = new QuoteSection();

                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());
                    }
                }

                data.setSectionTitle(quoteSection.getSectionTitle());

                data.setSectionOrder(quoteSection.getSectionOrder());

                data.setQuote(quoteSection.getQuote());

                data.setActiveAt(headers.getOperatedAt());
                data.setExpireAt(null);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                quoteSectionRepository.save(data);


                List<QuoteItemCharge> quoteItemCharges = quoteSection.getQuoteItemCharges() != null ? new ArrayList<>(quoteSection.getQuoteItemCharges()) : new ArrayList<>();

                if (!quoteItemCharges.isEmpty()) {

                    for (QuoteItemCharge quoteItemCharge : quoteItemCharges) {

                        quoteItemCharge.setQuoteSection(data);
                        quoteItemCharge.setQuote(quoteSection.getQuote());

                    }
                }

                quoteItemChargeService.saveAll(headers, quoteItemCharges, quoteSection.getDeletedQuoteItemChargeIds());

            }
        }
    }
}

