package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.service;

import com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.model.BranchCurrency;
import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;
import java.util.UUID;

public interface BranchCurrencyService {

    UUID save(BranchCurrency branchCurrency);
    void saveAll(Headers headers, List<BranchCurrency> branchCurrencies, List<UUID> deletedBranchCurrencyIds);
    Map<String, Object> getSelectionList(Headers headers, Map<String, Object> filter, List<String> field, List<Map<String, String>> sorting);
}
