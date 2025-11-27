
package com.backend.tl1system_fwf_logistics_spring.app.branchCurrency.repository;

import com.backend.tl1system_fwf_logistics_spring.base.Headers;

import java.util.List;
import java.util.Map;

public interface BranchCurrencyDao {

    Integer countListing(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);

    List<Map<String, Object>> getSelectionList(Headers headers, Map<String, Object> filter, List<String> fields, List<Map<String, String>> sorting);
}

