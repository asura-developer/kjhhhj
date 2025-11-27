
package com.backend.tl1system_fwf_logistics_spring.app.quote.service;

import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model.CurrencyRate;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository.CurrencyRateRepository;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.model.MasterQuote;
import com.backend.tl1system_fwf_logistics_spring.app.masterQuote.repository.MasterQuoteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quote.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quote.repository.QuoteDao;
import com.backend.tl1system_fwf_logistics_spring.app.quote.repository.QuoteRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.model.QuoteCommodity;
import com.backend.tl1system_fwf_logistics_spring.app.quoteCommodity.service.QuoteCommodityService;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.QuoteItemCharge;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository.QuoteItemChargeRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.service.QuoteItemChargeService;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.model.QuoteSection;
import com.backend.tl1system_fwf_logistics_spring.app.quoteSection.service.QuoteSectionService;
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
public class QuoteServiceImpl implements QuoteService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final QuoteDao quoteDao;
    private final QuoteRepository quoteRepository;
    private final QuoteMapStruct quoteMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final QuoteCommodityService quoteCommodityService;
    private final QuoteItemChargeService quoteItemChargeService;
    private final CurrencyRateRepository currencyRateRepository;
    private final QuoteItemChargeRepository quoteItemChargeRepository;
    private final QuoteSectionService quoteSectionService;
    private final MasterQuoteRepository masterQuoteRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? quoteDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> quote = quoteDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : quote.size()), quote);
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
    public Map<String, Object> getDetailByMasterQuoteId(Headers headers, UUID masterQuoteId) {
        return quoteDao.getDetailByMasterQuoteId(headers, masterQuoteId);
    }

    @Override
    public Map<String, Object> getStatementAmountByShipment(Headers headers, Map<String, Object> filter) {
        return quoteDao.getStatementAmountByShipment(headers, filter);
    }

    @Override
    public List<Map<String, Object>> getShipmentQuoteAvailableList(Headers headers, UUID shipmentId) {
        return quoteDao.getShipmentQuoteAvailableList(headers, shipmentId);
    }

    @Override
    public List<Map<String, Object>> getQuoteBill(Headers headers, List<UUID> quoteIds) {
        return quoteDao.getQuoteBill(headers, quoteIds);
    }

    @Override
    public List<Map<String, Object>> getIssuedHistoryList(Headers headers, Map<String, Object> filter) {
        return quoteDao.getIssuedHistoryList(headers, filter);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, Quote quote) {

        List<QuoteCommodity> quoteCommodities = quote.getQuoteCommodities() != null ? new ArrayList<>(quote.getQuoteCommodities()) : new ArrayList<>();
        List<QuoteSection> quoteSections = quote.getQuoteSections() != null ? new ArrayList<>(quote.getQuoteSections()) : new ArrayList<>();

        // MASTER QUOTE
        MasterQuote masterQuote = quote.getMasterQuote();

        masterQuoteRepository.save(masterQuote);

        // END MASTER QUOTE

        quote.setMasterQuote(masterQuote);
        quoteRepository.save(quote);

        // Update last quoteId to master quote

        MasterQuote masterQuoteData = masterQuoteRepository.findByMasterQuoteId(masterQuote.getMasterQuoteId());
        masterQuoteData.setLastQuote(quote);
        masterQuoteRepository.save(masterQuoteData);

        // End update last quoteId to master quote


        // QUOTE COMMODITY
        if (!quoteCommodities.isEmpty()) {
            for (QuoteCommodity quoteCommodity : quoteCommodities) {
                quoteCommodity.setQuote(quote);
            }
        }
        quoteCommodityService.saveAll(headers, quoteCommodities, quote.getDeletedQuoteCommodityIds());

        // QUOTE SECTION
        if (!quoteSections.isEmpty()) {
            int index = 1;
            for (QuoteSection quoteSection : quoteSections) {
                quoteSection.setQuote(quote);
                quoteSection.setSectionOrder(index);
                index++;
            }
        }
        quoteSectionService.saveAll(headers, quoteSections, quote.getDeletedQuoteSectionIds());


        // RE-UPDATE VALUE TO QUOTE

        CurrencyRate baseCurrencyExchange = null;
        CurrencyRate usdCurrencyExchange = null;

        if (quote.getCurrency() != null) {
            baseCurrencyExchange = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), quote.getCurrency().getCurrencyId());
            usdCurrencyExchange = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), UUID.fromString("b1fc53ab-a2b7-41a9-afca-0c6d6760c111"));
        }

        double baseExchange = (baseCurrencyExchange != null && baseCurrencyExchange.getExchangeRate() != null) ? baseCurrencyExchange.getExchangeRate() : 0;
        double usdExchange = (usdCurrencyExchange != null && usdCurrencyExchange.getExchangeRate() != null) ? usdCurrencyExchange.getExchangeRate() : 0;


        List<QuoteItemCharge> quoteItemCharges = new ArrayList<>(quoteItemChargeRepository.findByQuoteId(quote.getQuoteId()));

        double totalStatementAmount = 0;
        double totalStatementAmountUsd = 0;

        double totalVatAmount = 0;
        double totalVatAmountUsd = 0;

        double grandTotalStatementAmount = 0;
        double grandTotalStatementAmountUsd = 0;

        for (QuoteItemCharge quoteItemCharge : quoteItemCharges) {

            totalStatementAmount += quoteItemCharge.getTotalAmount() != null ? appUtil.roundNumber(quoteItemCharge.getTotalAmount(), 2) : 0;
            totalStatementAmountUsd += quoteItemCharge.getTotalAmountUsd() != null ? appUtil.roundNumber(quoteItemCharge.getTotalAmountUsd(), 2) : 0;

            totalVatAmount += quoteItemCharge.getVatAmount() != null ? appUtil.roundNumber(quoteItemCharge.getVatAmount(), 2) : 0;
            totalVatAmountUsd += quoteItemCharge.getVatAmountUsd() != null ? appUtil.roundNumber(quoteItemCharge.getVatAmountUsd(), 2) : 0;

            grandTotalStatementAmount += quoteItemCharge.getGrandTotalAmount() != null ? appUtil.roundNumber(quoteItemCharge.getGrandTotalAmount(), 2) : 0;
            grandTotalStatementAmountUsd += quoteItemCharge.getGrandTotalAmountUsd() != null ? appUtil.roundNumber(quoteItemCharge.getGrandTotalAmountUsd(), 2) : 0;
        }

        quote.setTotalAmount(totalStatementAmount);
        quote.setTotalAmountUsd(totalStatementAmountUsd);

        quote.setVatAmount(totalVatAmount);
        quote.setVatAmountUsd(totalVatAmountUsd);

        quote.setGrandTotalAmount(grandTotalStatementAmount);
        quote.setGrandTotalAmountUsd(grandTotalStatementAmountUsd);

        quoteRepository.save(quote);

        return masterQuote.getMasterQuoteId();

    }
}

