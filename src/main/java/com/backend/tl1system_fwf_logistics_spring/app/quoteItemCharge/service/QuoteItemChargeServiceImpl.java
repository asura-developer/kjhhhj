
package com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.service;

import com.backend.tl1system_fwf_logistics_spring.app.currency.model.Currency;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.model.CurrencyRate;
import com.backend.tl1system_fwf_logistics_spring.app.currencyRate.repository.CurrencyRateRepository;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.model.*;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository.QuoteItemChargeDao;
import com.backend.tl1system_fwf_logistics_spring.app.quoteItemCharge.repository.QuoteItemChargeRepository;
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
public class QuoteItemChargeServiceImpl implements QuoteItemChargeService {

    private final AppUtil appUtil;
    private final AuthUtil authUtil;
    private final SqlUtil sqlUtil;
    private final MsgLocaleUtil msgLocaleUtil;
    private final QuoteItemChargeDao quoteItemChargeDao;
    private final QuoteItemChargeRepository quoteItemChargeRepository;
    private final QuoteItemChargeMapStruct quoteItemChargeMapStruct;
    private final JdbcTemplate jdbcTemplate;
    private final CurrencyRateRepository currencyRateRepository;

    @Override
    public Map<String, Object> getList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting) {

        int pageNum = (int) filter.get("pageNum");
        int pageSize = (int) filter.get("pageSize");

        int total = pageSize > 0 ? quoteItemChargeDao.countListing(headers, filter, fields, sorting) : 0;
        List<Map<String, Object>> quoteItemCharge = quoteItemChargeDao.getList(headers, filter, fields, sorting);
        return Paginate.starPage(pageNum, pageSize, (total > 0 ? total : quoteItemCharge.size()), quoteItemCharge);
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
    public Map<String, Object> getDetailByQuoteItemChargeId(Headers headers, UUID quoteItemChargeId) {
        return quoteItemChargeDao.getDetailByQuoteItemChargeId(headers, quoteItemChargeId);
    }

    @Override
    @Transactional
    public UUID save(Headers headers, QuoteItemCharge quoteItemCharge) {


        return null;

    }

    @Override
    @Transactional
    public void saveAll(Headers headers, List<QuoteItemCharge> quoteItemCharges, List<UUID> deletedQuoteItemChargeIds) {

        if (deletedQuoteItemChargeIds != null && !deletedQuoteItemChargeIds.isEmpty()) {
            quoteItemChargeRepository.deleteByQuoteItemChargeId(deletedQuoteItemChargeIds, headers.getOperatedBy().getUserAuthId(), headers.getOperatedAt());
        }

        if(!quoteItemCharges.isEmpty()) {

            for (QuoteItemCharge quoteItemCharge : quoteItemCharges) {

                QuoteItemCharge data = null;

                if (quoteItemCharge.getQuoteItemChargeId() == null) {

                    data = new QuoteItemCharge();

                    data.setCreatedBy(headers.getOperatedBy());
                    data.setCreatedAt(headers.getOperatedAt());

                    data.setActiveAt(headers.getOperatedAt());
                    data.setExpireAt(null);

                } else {

                    data = quoteItemChargeRepository.findByQuoteItemChargeId(quoteItemCharge.getQuoteItemChargeId());

                    if(data != null) {

                        data.setUpdatedBy(headers.getOperatedBy());
                        data.setUpdatedAt(headers.getOperatedAt());

                    } else {

                        data = new QuoteItemCharge();

                        data.setCreatedBy(headers.getOperatedBy());
                        data.setCreatedAt(headers.getOperatedAt());

                        data.setActiveAt(headers.getOperatedAt());
                        data.setExpireAt(null);
                    }
                }

                Currency currency = quoteItemCharge.getCurrency();

                CurrencyRate baseCurrencyRate = null;
                CurrencyRate usdCurrencyRate = null;

                if (currency != null) {
                    baseCurrencyRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), currency.getCurrencyId());
                    usdCurrencyRate = currencyRateRepository.findByCurrencyIdActive(headers.getCompany().getCompanyId(), UUID.fromString("b1fc53ab-a2b7-41a9-afca-0c6d6760c111"));
                }

                Double baseExchangeRate = (baseCurrencyRate != null && baseCurrencyRate.getExchangeRate() != null) ? baseCurrencyRate.getExchangeRate() : 0;
                Double usdExchangeRate = (usdCurrencyRate != null && usdCurrencyRate.getExchangeRate() != null) ? usdCurrencyRate.getExchangeRate() : 0;
                Double vatRate = quoteItemCharge.getVatRate() != null ? appUtil.roundNumber(quoteItemCharge.getVatRate(), 2) : 0;

                Double quantity = quoteItemCharge.getQuantity() != null ? appUtil.roundNumber(quoteItemCharge.getQuantity(), 3) : 0;

                Double amount = quoteItemCharge.getAmount() != null ? appUtil.roundNumber(quoteItemCharge.getAmount(), 2) : 0;
                Double amountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(amount / baseExchangeRate * usdExchangeRate, 2) : 0;

                Double totalAmount = appUtil.roundNumber((amount * quantity), 2);
                Double totalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(totalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

                Double vatAmount = appUtil.roundNumber(totalAmount * vatRate / 100, 2);
                Double vatAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(vatAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

                Double grandTotalAmount = appUtil.roundNumber(totalAmount + vatAmount, 2);
                Double grandTotalAmountUsd = (baseExchangeRate > 0 && usdExchangeRate > 0) ? appUtil.roundNumber(grandTotalAmount / baseExchangeRate * usdExchangeRate, 2) : 0;

                data.setQuoteSection(quoteItemCharge.getQuoteSection());
                data.setQuote(quoteItemCharge.getQuote());
                data.setItemChargeType(quoteItemCharge.getItemChargeType());
                data.setItemChargeTitle(quoteItemCharge.getItemChargeTitle());
                data.setChargeableOption(quoteItemCharge.getChargeableOption());
                data.setAmount(amount);
                data.setAmountUsd(amountUsd);
                data.setCurrency(currency);
                data.setExchangeRate(baseExchangeRate);
                data.setQuantity(quantity);
                data.setTotalAmount(totalAmount);
                data.setTotalAmountUsd(totalAmountUsd);
                data.setVatRate(vatRate);
                data.setVatAmount(vatAmount);
                data.setVatAmountUsd(vatAmountUsd);
                data.setGrandTotalAmount(grandTotalAmount);
                data.setGrandTotalAmountUsd(grandTotalAmountUsd);

                data.setOperationStatus(1);
                data.setVisibleStatus(1);
                data.setEnableStatus(1);
                data.setDeletedStatus(0);

                quoteItemChargeRepository.save(data);

            }

        }
    }

}

